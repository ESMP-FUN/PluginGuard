rootProject.name = "PluginGuard"

// Shared code and the Dialog setup screens. The root project packs them into the one jar
// that ships. Nothing in PluginGuard differs per Minecraft version at compile time (the
// server internals are reached by name), so there are no adapter modules yet.
include("common", "dialog")
