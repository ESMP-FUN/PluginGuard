package io.github.darkstarworks.setup

/**
 * The settings `/pluginguard setup` walks through, in order: the two choices, the switches that
 * ship on, then the two that ship off, with aggressive mode last since it takes the most work.
 * Every one applies straight away through [SetupController]. To add a step, add it here and its
 * `setup.steps.<id>` text in messages.yml; `SetupCatalogPathsTest` checks both exist.
 */
object SetupCatalog {

    val steps: List<SetupStep> = listOf(
        choice("hide-mode", "hide-mode", listOf("unknown-command", "empty", "fake-list", "permission-denied")),
        choice("score-threshold", "logging.detection.score-threshold", listOf(3, 5, 8)),

        SetupStep.Toggle("hide-server-brand", "hide-server-brand", default = true),
        SetupStep.Toggle("hide-plugin-channels", "hide-plugin-channels", default = true),
        SetupStep.Toggle("hide-tab-completion", "hide-tab-completion", default = true),
        SetupStep.Toggle("block-namespaced-commands", "block-namespaced-commands", default = true),
        SetupStep.Toggle("block-common-plugin-commands", "block-common-plugin-commands", default = true),
        SetupStep.Toggle("block-unknown-commands", "block-unknown-commands", default = true),
        SetupStep.Toggle("detection", "logging.detection.enabled", default = true),

        SetupStep.Toggle("log-to-file", "logging.log-to-file", default = false),
        SetupStep.Toggle("aggressive-mode", "aggressive-mode", default = false),
    )

    fun stepAt(index: Int): SetupStep? = steps.getOrNull(index)
    val count: Int get() = steps.size

    private fun choice(id: String, path: String, values: List<Any>) =
        SetupStep.Choice(id, path, values.map { ChoiceOption("$it", "setup.steps.$id.options.$it", it) })
}
