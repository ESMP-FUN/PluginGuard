package io.github.darkstarworks

/** Part of a chat line; with a [command] it is a button that runs it when clicked. */
class ChatPiece(val text: String, val command: String? = null, val hover: String? = null)
