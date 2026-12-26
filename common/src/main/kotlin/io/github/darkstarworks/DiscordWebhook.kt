package io.github.darkstarworks

import java.net.URI
import java.net.URISyntaxException

object DiscordWebhook {

    /** True if [url] is a complete https address; any host may be used, for people with a relay. */
    fun isValid(url: String): Boolean = try {
        val uri = URI(url)
        uri.scheme.equals("https", ignoreCase = true) && uri.host != null
    } catch (_: URISyntaxException) {
        false
    }

    /** What to tell the owner about an answer that isn't a success. */
    fun problem(status: Int): String = when (status) {
        401, 403, 404 -> "Discord doesn't know this webhook (HTTP $status). Check discord-webhook in config.yml."
        429 -> "Discord got too many messages in a short time, so nothing was posted (HTTP 429). Your settings are fine."
        in 500..599 -> "Discord has a problem right now, so nothing was posted (HTTP $status). Your settings are fine."
        else -> "Discord refused the message (HTTP $status)."
    }
}
