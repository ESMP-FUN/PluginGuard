package io.github.darkstarworks

import io.netty.channel.Channel
import io.netty.channel.ChannelDuplexHandler
import io.netty.channel.ChannelFuture
import io.netty.channel.ChannelHandler
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelInboundHandlerAdapter
import io.netty.channel.ChannelInitializer
import io.netty.channel.ChannelPromise
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import java.util.concurrent.ConcurrentHashMap

/**
 * Rewrites the `minecraft:brand` and `minecraft:register` payloads before they reach the client, and on
 * Spigot the command names in TAB answers.
 *
 * The brand goes out in the configuration phase, before PlayerJoinEvent, so the handler is added to every
 * connection from the server channel. Server types are found by reflection; any failure sends the
 * packet unchanged.
 */
class PacketSpoofer(private val plugin: PluginGuard) {

    private val handlerName = "pluginguard_brand"
    private val serverHandlerName = "PluginGuardServerChannelHandler"

    @Volatile
    private var installed = false

    // Every player is sent a brand when they join, so the first one shows whether the packets are readable here.
    @Volatile
    private var brandSeen = false

    @Volatile
    private var failed = false

    @Volatile
    private var namesFailed = false

    /** Whether the brand and channels can be hidden in game here. Off Paper that is only known once somebody joined. */
    val isWorking: Boolean get() = installed && !failed && (brandSeen || Platform.isPaper)

    private val hookedServerChannels = ArrayList<Channel>()

    // Connections carrying our handler. A handler left behind after this plugin is disabled (or
    // replaced by an update installed without a restart) would keep the old class loader alive.
    private val hookedChildren: MutableSet<Channel> = ConcurrentHashMap.newKeySet()

    private val childInitializer = object : ChannelInitializer<Channel>() {
        override fun initChannel(ch: Channel) {
            // packet_handler isn't in the child pipeline yet when initChannel runs.
            ch.eventLoop().execute {
                try {
                    val pipeline = ch.pipeline()
                    if (installed && pipeline.get("packet_handler") != null && pipeline.get(handlerName) == null) {
                        pipeline.addBefore("packet_handler", handlerName, PayloadHandler())
                        hookedChildren.add(ch)
                        ch.closeFuture().addListener { hookedChildren.remove(ch) }
                        // disable() may have gone through the list just before this one was on it.
                        if (!installed) pipeline.remove(handlerName)
                    }
                } catch (_: Throwable) {
                    // Closed mid-handshake.
                }
            }
        }
    }

    @ChannelHandler.Sharable
    private inner class ServerChannelHandler : ChannelInboundHandlerAdapter() {
        override fun channelRead(ctx: ChannelHandlerContext, msg: Any) {
            (msg as? Channel)?.pipeline()?.addFirst(childInitializer)
            ctx.fireChannelRead(msg)
        }
    }

    private val serverChannelHandler = ServerChannelHandler()

    fun enable() {
        // The server opens its port before it enables plugins; the retries are for one that opens it later.
        tryInstall(attemptsLeft = 20)
    }

    private fun tryInstall(attemptsLeft: Int) {
        val channels = try {
            serverChannels()
        } catch (e: Throwable) {
            plugin.logger.warning("Can't hide the in-game server brand or plugin channels on this server version (${e.message}).")
            return
        }

        if (channels.isEmpty()) {
            if (attemptsLeft <= 0) {
                plugin.logger.warning("Can't hide the in-game server brand or plugin channels: the server never opened its port.")
                return
            }
            Platform.runGlobalLater(plugin, 5L) { tryInstall(attemptsLeft - 1) }
            return
        }

        installed = true
        if (Platform.isPaper) plugin.logger.info("Hooked into ${channels.size} network listener(s) to hide the in-game server brand and plugin channels.")
        for (future in channels) {
            val serverChannel = future.channel() ?: continue
            serverChannel.eventLoop().execute {
                synchronized(hookedServerChannels) {
                    if (installed && serverChannel.pipeline().get(serverHandlerName) == null) {
                        serverChannel.pipeline().addFirst(serverHandlerName, serverChannelHandler)
                        hookedServerChannels.add(serverChannel)
                    }
                }
            }
        }
    }

    fun disable() {
        if (!installed) return
        installed = false
        val servers = synchronized(hookedServerChannels) { ArrayList(hookedServerChannels).also { hookedServerChannels.clear() } }
        for (ch in servers) removeHandler(ch, serverHandlerName)
        for (ch in hookedChildren) removeHandler(ch, handlerName)
        hookedChildren.clear()
    }

    private fun removeHandler(ch: Channel, name: String) {
        try {
            ch.eventLoop().execute {
                if (ch.pipeline().get(name) != null) ch.pipeline().remove(name)
            }
        } catch (_: Throwable) {
        }
    }

    /** MinecraftServer.getConnection() -> the List<ChannelFuture> of bound listeners. */
    @Suppress("UNCHECKED_CAST")
    private fun serverChannels(): List<ChannelFuture> {
        val craftServer = Bukkit.getServer()
        val mcServer = craftServer.javaClass.getMethod("getServer").invoke(craftServer)

        val connection = mcServer.javaClass.methods.firstOrNull { m ->
            m.parameterCount == 0 && m.returnType.simpleName == "ServerConnectionListener"
        }?.invoke(mcServer)
            ?: mcServer.javaClass.getMethod("getConnection").invoke(mcServer)

        for (field in connection.javaClass.declaredFields) {
            if (!List::class.java.isAssignableFrom(field.type)) continue
            field.isAccessible = true
            val list = field.get(connection) as? List<*> ?: continue
            if (list.isEmpty()) continue
            if (list.first() is ChannelFuture) return list as List<ChannelFuture>
        }
        return emptyList()
    }

    private inner class PayloadHandler : ChannelDuplexHandler() {
        override fun write(ctx: ChannelHandlerContext, msg: Any, promise: ChannelPromise) {
            val out = try {
                if (msg.javaClass.simpleName == SuggestionFilter.PACKET) filterNames(ctx, msg) else rewrite(msg) ?: msg
            } catch (e: Throwable) {
                if (!failed) {
                    failed = true
                    plugin.logger.warning("Can't hide the in-game server brand or plugin channels on this server version ($e).")
                }
                msg
            }
            if (out === ChannelFilter.DROP) {
                promise.setSuccess()
                return
            }
            super.write(ctx, out, promise)
        }
    }

    /** Paper does this in PaperListener.onSendSuggestions. */
    private fun filterNames(ctx: ChannelHandlerContext, msg: Any): Any {
        if (Platform.isPaper) return msg
        return try {
            val connection = ctx.pipeline().get("packet_handler")
            val listener = connection.javaClass.getMethod("getPacketListener").invoke(connection)
            val player = listener.javaClass.getMethod("getCraftPlayer").invoke(listener) as Player
            SuggestionFilter.filter(msg) { plugin.hidesFromTab(player, it) } ?: msg
        } catch (e: Exception) {
            if (!namesFailed) {
                namesFailed = true
                plugin.logger.warning("Can't hide command names from modified games that ask for them on this server version ($e).")
            }
            msg
        }
    }

    /** A replacement packet, [ChannelFilter.DROP] to send nothing, or null to send [msg] unchanged. */
    private fun rewrite(msg: Any): Any? {
        val cls = msg.javaClass
        if (cls.simpleName != "ClientboundCustomPayloadPacket" || !cls.isRecord) return null

        val components = cls.recordComponents
        for (comp in components) {
            val payload = comp.accessor.invoke(msg) ?: continue
            val newPayload = when (payload.javaClass.simpleName) {
                "BrandPayload" -> {
                    brandSeen = true
                    if (plugin.currentSettings().hideServerBrand) rebuildBrand(payload) else null
                }
                "DiscardedPayload" -> {
                    val s = plugin.currentSettings()
                    if (s.hidePluginChannels) ChannelFilter.filter(payload, s.allowedPluginChannels) else null
                }
                else -> null
            } ?: return null
            if (newPayload === ChannelFilter.DROP) return newPayload

            val args = components.map { if (it === comp) newPayload else it.accessor.invoke(msg) }
            val ctor = cls.getDeclaredConstructor(*components.map { it.type }.toTypedArray())
            ctor.isAccessible = true
            return ctor.newInstance(*args.toTypedArray())
        }
        return null
    }

    private fun rebuildBrand(payload: Any): Any {
        val ctor = payload.javaClass.getDeclaredConstructor(String::class.java)
        ctor.isAccessible = true
        return ctor.newInstance(plugin.currentSettings().fakeServerBrand)
    }
}
