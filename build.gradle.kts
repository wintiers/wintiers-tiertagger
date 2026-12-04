import java.util.Properties
import net.fabricmc.loom.api.LoomGradleExtensionAPI

plugins {
    id("net.fabricmc.fabric-loom") version "1.19.7" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.19.7" apply false
}

val minecraft = providers.gradleProperty("minecraft").get()
val versionProps = Properties().apply {
    val file = rootDir.resolve("versions/$minecraft.properties")
    require(file.exists()) { "Unsupported Minecraft version $minecraft (no versions/$minecraft.properties)" }
    file.inputStream().use(::load)
}

fun prop(name: String): String = versionProps.getProperty(name)

// Minecraft 1.21.x ships obfuscated and needs Mojang's mappings and remapping; 26.x does not.
val obfuscated = prop("obfuscated").toBoolean()
val javaVersion = prop("java_version").toInt()
apply(plugin = if (obfuscated) "net.fabricmc.fabric-loom-remap" else "net.fabricmc.fabric-loom")
val loom = extensions.getByType<LoomGradleExtensionAPI>()

val modVersion = providers.gradleProperty("mod_version").get()

group = providers.gradleProperty("maven_group").get()
version = "$modVersion+mc$minecraft"

extensions.configure<BasePluginExtension> {
    archivesName = "wintiers-tiertagger"
}

extensions.configure<JavaPluginExtension> {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

extensions.getByType<SourceSetContainer>().named("main") {
    prop("compat").split(",").forEach { java.srcDir("src/compat/${it.trim()}/java") }
}

repositories {
    maven("https://maven.terraformersmc.com/releases/") {
        content { includeGroup("com.terraformersmc") }
    }
}

loom.apply {
    runs.named("client") {
        runDir = "run"
        ideConfigGenerated(true)
        providers.gradleProperty("wintiers.api").orNull?.let { vmArg("-Dwintiers.api=$it") }
    }
}

dependencies {
    val impl = if (obfuscated) "modImplementation" else "implementation"
    val compileOnlyDep = if (obfuscated) "modCompileOnly" else "compileOnly"
    "minecraft"("com.mojang:minecraft:${prop("minecraft_version")}")
    if (obfuscated) {
        "mappings"(loom.officialMojangMappings())
    }
    impl("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
    impl("net.fabricmc.fabric-api:fabric-api:${prop("fabric_api_version")}")
    (compileOnlyDep)("com.terraformersmc:modmenu:${prop("modmenu_version")}") {
        isTransitive = false
    }
}

tasks.named<ProcessResources>("processResources") {
    val expansions = mapOf(
        "version" to version.toString(),
        "minecraft_range" to prop("minecraft_range"),
        "loader_version" to providers.gradleProperty("loader_version").get(),
        "java_version" to javaVersion.toString(),
    )
    inputs.properties(expansions)
    filesMatching(listOf("fabric.mod.json", "wintiers-tiertagger.mixins.json")) {
        expand(expansions)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaVersion
}

tasks.named<Jar>("jar") {
    from("LICENSE") {
        rename { "LICENSE_wintiers-tiertagger" }
    }
}
