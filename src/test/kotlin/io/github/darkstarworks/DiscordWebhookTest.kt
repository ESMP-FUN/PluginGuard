package io.github.darkstarworks

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DiscordWebhookTest {

    @Test
    fun `only complete https addresses are accepted`() {
        assertTrue(DiscordWebhook.isValid("https://discord.com/api/webhooks/1/abc-_"))
        assertTrue(DiscordWebhook.isValid("https://relay.example.com/hook"))
        for (bad in listOf("http://discord.com/api/webhooks/1/a", "https://", "https://discord.com/api /1", "discord.com/api")) {
            assertFalse(DiscordWebhook.isValid(bad), bad)
        }
    }

    @Test
    fun `config yml is only blamed for a wrong webhook`() {
        assertTrue("config.yml" in DiscordWebhook.problem(404))
        for (status in listOf(429, 500, 503)) assertFalse("config.yml" in DiscordWebhook.problem(status), "$status")
    }
}
