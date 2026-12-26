import org.gradle.api.attributes.java.TargetJvmVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import proguard.gradle.ProGuardTask

buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        // 7.9.1+ reads Java 25 class files (the Paper 26.x API).
        classpath("com.guardsquare:proguard-gradle:7.10.0")
        classpath("org.jetbrains.kotlin:kotlin-metadata-jvm:2.5.0")
    }
    configurations.classpath {
        resolutionStrategy.force("org.jetbrains.kotlin:kotlin-metadata-jvm:2.5.0")
    }
}

plugins {
    kotlin("jvm") version "2.5.0"
    id("com.gradleup.shadow") version "9.6.1"
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

group = "io.github.darkstarworks"
version = "1.6.0"

// ============================================================================
// One jar for every supported Minecraft version (1.21 and newer, Paper,
// Folia and Spigot):
//   ./gradlew build     build/libs/PluginGuard-<version>.jar
//
// common holds the plugin and is held to the oldest API, so nothing newer
// sneaks in. dialog holds the setup menu, which needs the 1.21.7 API; it is
// only ever created by name, on servers that have the Dialog API.
//
// ./gradlew build -PcheckApi=26.4.1.build.84-alpha compiles both against
// another Paper API instead, to see whether a new Minecraft version breaks
// anything. Such a jar is only for that check, never for release.
// ============================================================================
val paper121 = "1.21.1-R0.1-SNAPSHOT"
val paper264 = "26.4.1.build.84-alpha"
val checkApi = findProperty("checkApi") as String?

val paperApi = mapOf(
    ":common" to (checkApi ?: paper121),
    ":dialog" to (checkApi ?: "1.21.7-R0.1-SNAPSHOT"),
)

val pluginPulse = "com.github.ESMP-FUN.PluginPulse:pluginpulse-core:v0.13.0"
// The server ships Netty (4.1 on 1.21.x, 4.2 on 26.x); only API common to both is used.
val netty = listOf("io.netty:netty-transport:4.1.101.Final", "io.netty:netty-buffer:4.1.101.Final", "io.netty:netty-common:4.1.101.Final")

allprojects {
    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/") {
            name = "papermc-repo"
        }
        // Each extra repository may only serve its own packages, so nothing else can be swapped in.
        maven("https://jitpack.io") {
            name = "jitpack"
            content { includeGroup("com.github.ESMP-FUN.PluginPulse") }
        }
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/") {
            name = "spigot"
            content { includeGroup("org.spigotmc") }
        }
    }

    apply(plugin = "org.jetbrains.kotlin.jvm")

    // JDK 25 compiles everything (Paper 26.x publishes Java 25 jars only, and Gradle 9
    // enforces the attribute); the output stays Java 21 so 1.21 servers can load it.
    configure<KotlinJvmProjectExtension> {
        jvmToolchain(25)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
            freeCompilerArgs.add("-Xjdk-release=21")
        }
    }
    tasks.withType<JavaCompile>().configureEach { options.release.set(21) }
    configurations.matching { it.isCanBeResolved }.configureEach {
        attributes { attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25) }
    }
}

subprojects {
    dependencies {
        "compileOnly"("io.papermc.paper:paper-api:${paperApi.getValue(path)}")
        if (path != ":common") "compileOnly"(project(":common"))
    }
}

project(":common") {
    dependencies {
        netty.forEach { "compileOnly"(it) }
        "compileOnly"(pluginPulse)
    }
}

dependencies {
    implementation(project(":common"))
    implementation(project(":dialog"))
    implementation(kotlin("stdlib"))
    // Update checks and checksum-verified downloads. Relocated in the jar.
    implementation(pluginPulse)

    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(kotlin("test"))
    testImplementation("io.papermc.paper:paper-api:$paper121")
    netty.forEach { testImplementation(it) }
}

tasks.test { useJUnitPlatform() }

val proguardLibraries: Configuration = configurations.create("proguardLibraries")
// Read before the Paper API, so ProGuard sees Bukkit's classes as Spigot has them. Otherwise a stack
// frame it works out can name a Paper-only type, and Spigot then refuses to load that class.
val proguardSpigot: Configuration = configurations.create("proguardSpigot")

dependencies {
    proguardSpigot("org.spigotmc:spigot-api:1.21.11-R0.1-SNAPSHOT") { isTransitive = false }
    proguardLibraries("io.papermc.paper:paper-api:$paper264")
    netty.forEach { proguardLibraries(it) }
}

tasks.processResources {
    val props = mapOf("version" to version)
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") { expand(props) }
}

tasks.jar { enabled = false }

// The full jar before shrinking; only an input for proguardJar.
tasks.shadowJar {
    archiveClassifier.set("full")
    destinationDirectory.set(layout.buildDirectory.dir("shadow"))
    from("SOURCE-AVAILABLE.txt")
    // So it can't clash with another plugin's copy of PluginPulse.
    relocate("io.github.darkstarworks.pluginpulse", "io.github.darkstarworks.pluginguard.pluginpulse")
    // Shrunk below, so another plugin that looks for Kotlin must never find this copy.
    relocate("kotlin", "io.github.darkstarworks.pluginguard.kotlin")
    exclude("META-INF/maven/**", "META-INF/versions/**", "module-info.class", "META-INF/*.kotlin_module")
}

val shippedJar = layout.buildDirectory.file("libs/${rootProject.name}-$version.jar")

val proguardJar = tasks.register<ProGuardTask>("proguardJar") {
    dependsOn(tasks.shadowJar)
    injars(tasks.shadowJar.flatMap { it.archiveFile })
    outjars(shippedJar)
    configuration("proguard-rules.pro")

    // JDK 21's modules: the oldest Java the jar runs on, and JDK 25 ships without jmods.
    val jmods = javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) }
        .map { it.metadata.installationPath.dir("jmods") }
    listOf("java.base", "java.logging", "java.net.http", "java.desktop", "java.sql")
        .forEach { m -> libraryjars(jmods.map { it.file("$m.jmod") }) }
    libraryjars(proguardSpigot)
    libraryjars(proguardLibraries)
}

tasks.assemble { dependsOn(proguardJar) }

runPaper {
    disablePluginJarDetection()
}

tasks.runServer {
    dependsOn(proguardJar)
    // ./gradlew runServer -PrunMc=1.21.1 boots the same jar on another version.
    val mc = (findProperty("runMc") as String?) ?: "26.4.1"
    minecraftVersion(mc)
    // 1.21 servers run on Java 21, 26.x on Java 25.
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(if (mc.startsWith("1.")) 21 else 25))
    })
    pluginJars(shippedJar)
    // Runs in the shared test server for this version, see ../test-servers/README.md.
    runDirectory.set(file("../test-servers/paper-$mc"))
    jvmArgs("-DbundlerRepoDir=${file("../test-servers/shared").path}", "-Xms256M", "-Xmx1G")
}
