import java.util.Properties

plugins {
    id("net.fabricmc.fabric-loom") version "1.19.7"
}

val minecraft = providers.gradleProperty("minecraft").get()
val versionProps = Properties().apply {
    val file = rootDir.resolve("versions/$minecraft.properties")
    require(file.exists()) { "Unsupported Minecraft version $minecraft (no versions/$minecraft.properties)" }
    file.inputStream().use(::load)
}

fun prop(name: String): String = versionProps.getProperty(name)

val modVersion = providers.gradleProperty("mod_version").get()

group = providers.gradleProperty("maven_group").get()
version = "$modVersion+mc$minecraft"

base {
    archivesName = "wintiers-tiertagger"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

sourceSets.main {
    java.srcDir("src/compat/${prop("compat")}/java")
}

repositories {
    maven("https://maven.terraformersmc.com/releases/") {
        content { includeGroup("com.terraformersmc") }
    }
}

loom {
    runs.named("client") {
        runDir = "run"
        ideConfigGenerated(true)
        providers.gradleProperty("wintiers.api").orNull?.let { vmArg("-Dwintiers.api=$it") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${prop("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
    implementation("net.fabricmc.fabric-api:fabric-api:${prop("fabric_api_version")}")
    compileOnly("com.terraformersmc:modmenu:${prop("modmenu_version")}") {
        isTransitive = false
    }
}

tasks.processResources {
    val expansions = mapOf(
        "version" to version.toString(),
        "minecraft_range" to prop("minecraft_range"),
        "loader_version" to providers.gradleProperty("loader_version").get(),
    )
    inputs.properties(expansions)
    filesMatching("fabric.mod.json") {
        expand(expansions)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 25
}

tasks.jar {
    from("LICENSE") {
        rename { "LICENSE_wintiers-tiertagger" }
    }
}
