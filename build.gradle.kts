plugins {
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("dev.architectury.architectury-pack200") version "0.1.3"
}

version = "1.0.0"
group = "com.claudeclient"

java { toolchain.languageVersion.set(JavaLanguageVersion.of(8)) }

loom {
    runConfigs { remove(getByName("server")) }
    forge { pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter()) }
}

repositories { mavenCentral() }

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")
}

tasks.withType<JavaCompile> { options.encoding = "UTF-8" }
tasks.withType<org.gradle.jvm.tasks.Jar> { archiveBaseName.set("ClaudeClient") }

tasks.processResources {
    val v = project.version.toString()
    inputs.property("version", v)
    filesMatching("mcmod.info") { expand("version" to v) }
}

tasks.jar {
    archiveClassifier.set("dev")
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
}
tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") { archiveClassifier.set("") }
