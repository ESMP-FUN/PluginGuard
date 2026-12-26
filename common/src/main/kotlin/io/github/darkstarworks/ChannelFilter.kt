package io.github.darkstarworks

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled

/** Takes hidden channels out of a register/unregister payload: channel names separated by NUL. */
object ChannelFilter {

    /** Returned when no channel is left, so nothing should be sent. */
    val DROP = Any()

    /** A replacement for [payload], [DROP], or null to leave it as it is. */
    fun filter(payload: Any, allowed: Set<String>): Any? {
        val cls = payload.javaClass
        if (!cls.isRecord) return null
        val components = cls.recordComponents
        val values = components.map {
            it.accessor.isAccessible = true
            it.accessor.invoke(payload)
        }
        val id = values.firstOrNull { it != null && it !is ByteArray && it !is ByteBuf }?.toString() ?: return null
        if (id != "minecraft:register" && id != "minecraft:unregister") return null

        // The names are a ByteBuf on 1.21.1 and a ByteArray on newer versions.
        val dataIndex = values.indexOfFirst { it is ByteArray || it is ByteBuf }
        if (dataIndex < 0) return null
        val data = values[dataIndex]
        val bytes = if (data is ByteBuf) ByteArray(data.readableBytes()).also { data.getBytes(data.readerIndex(), it) } else data as ByteArray

        val channels = String(bytes, Charsets.UTF_8).split('\u0000').filter { it.isNotEmpty() }
        val kept = channels.filter { it.lowercase() in allowed }
        if (kept.size == channels.size) return null
        if (kept.isEmpty()) return DROP

        val newBytes = kept.joinToString("") { it + "\u0000" }.toByteArray(Charsets.UTF_8)
        val args = values.toMutableList()
        args[dataIndex] = if (data is ByteBuf) Unpooled.wrappedBuffer(newBytes) else newBytes
        val ctor = cls.getDeclaredConstructor(*components.map { it.type }.toTypedArray())
        ctor.isAccessible = true
        return ctor.newInstance(*args.toTypedArray())
    }
}
