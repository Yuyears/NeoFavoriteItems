plugins {
    id("dev.architectury.loom")
    id("architectury-plugin")
}

architectury {
    platformSetupLoomIde()
    forge()
}

configurations.configureEach {
    exclude(group = "net.fabricmc", module = "fabric-log4j-util")
}

val shared = listOf(":common", ":common-client").map { project(it).sourceSets.main.get().output }

dependencies {
    shared.forEach { implementation(it) }
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings(loom.layered {
        officialMojangMappings()
    })

    add("forge", "net.minecraftforge:forge:${property("minecraft_version")}-${property("forge_version")}")
    compileOnly("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
}

loom {
    runs {
        named("client") {
            vmArg("-Dearlydisplay.disable=true")
            // 强制禁用早期显示窗口
            property("fml.earlyprogresswindow", "false")
        }
        named("server") {
            vmArg("-Dearlydisplay.disable=true")
            property("fml.earlyprogresswindow", "false")
        }
    }
}

loom.mods {
    create("neo_favorite_items") {
        sourceSet(sourceSets.main.get())
        sourceSet("main", ":common")
        sourceSet("main", ":common-client")
    }
}

val mixins = listOf("common", "forge", "forge.compat").map { "neo_favorite_items.$it.mixins.json" }
loom.forge {
    mixins.forEach { mixinConfig(it) }
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.FAIL
    from(shared)
    manifest.attributes("MixinConfigs" to mixins.joinToString(","))
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("META-INF/mods.toml") {
        expand("version" to project.version)
    }
}
