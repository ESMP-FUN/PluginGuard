# =============================================================================
# PluginGuard ProGuard configuration
# Shrink and optimize only. Names stay as they are, so error reports stay
# readable and no mapping file is needed.
# =============================================================================
-dontobfuscate
-optimizations !class/merging/*

# Plugin entry point, named in plugin.yml.
-keep class io.github.darkstarworks.PluginGuard { public *; }

# PluginPulse finds some of its own classes by name.
-keep class io.github.darkstarworks.pluginguard.pluginpulse.** { *; }

# The Dialog setup screens are created by name only (SetupCommand).
-keep class io.github.darkstarworks.setup.dialog.SetupTourDialog {
    public <init>(io.github.darkstarworks.PluginGuard, io.github.darkstarworks.setup.SetupController);
}

# Bukkit finds event handlers by reflection.
-keepclassmembers class * implements org.bukkit.event.Listener {
    @org.bukkit.event.EventHandler <methods>;
}

-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keepattributes Exceptions, InnerClasses, Signature, EnclosingMethod, *Annotation*, SourceFile, LineNumberTable

# The server provides these.
-dontwarn org.bukkit.**
-dontwarn io.papermc.**
-dontwarn com.destroystokyo.**
-dontwarn net.kyori.**
-dontwarn net.md_5.**
-dontwarn io.netty.**
-dontwarn com.google.**
-dontwarn org.jetbrains.annotations.**
-dontwarn org.jspecify.**
-dontwarn io.github.darkstarworks.pluginguard.kotlin.**
-dontnote io.github.darkstarworks.pluginguard.kotlin.**
-dontnote org.bukkit.**
-dontnote io.papermc.**
-dontnote jdk.internal.**
