package io.github.darkstarworks

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class ChannelFilterTest {

    @JvmRecord
    data class ArrayPayload(val id: String, val data: ByteArray)

    @JvmRecord
    data class BufferPayload(val id: String, val data: ByteBuf)

    private val names = "worldedit:cui\u0000voicechat:state\u0000".toByteArray()

    @Test
    fun `channels are dropped in both forms the server sends them in`() {
        assertSame(ChannelFilter.DROP, ChannelFilter.filter(ArrayPayload("minecraft:register", names), emptySet()))
        assertSame(ChannelFilter.DROP, ChannelFilter.filter(BufferPayload("minecraft:register", Unpooled.wrappedBuffer(names)), emptySet()))
    }

    @Test
    fun `allowed channels are kept in both forms`() {
        val allowed = setOf("worldedit:cui")
        val array = ChannelFilter.filter(ArrayPayload("minecraft:register", names), allowed) as ArrayPayload
        assertEquals("worldedit:cui\u0000", String(array.data))
        val buffer = ChannelFilter.filter(BufferPayload("minecraft:register", Unpooled.wrappedBuffer(names)), allowed) as BufferPayload
        assertEquals("worldedit:cui\u0000", buffer.data.toString(Charsets.UTF_8))
    }

    @Test
    fun `a buffer that is left alone can still be sent`() {
        val data = Unpooled.wrappedBuffer(names)
        assertNull(ChannelFilter.filter(BufferPayload("minecraft:register", data), setOf("worldedit:cui", "voicechat:state")))
        assertEquals(names.size, data.readableBytes())
    }

    @Test
    fun `other payloads are left alone`() {
        assertNull(ChannelFilter.filter(ArrayPayload("worldedit:cui", names), emptySet()))
    }
}
