plugins {
    id("dev.architectury.loom")
    id("architectury-plugin")
}

architectury {
    platformSetupLoomIde()
    fabric()
}

loom {
    mods {
        create("neo_favorite_items") {
            sourceSet(sourceSets.main.get())
            sourceSet("main", ":common")
            sourceSet("main", ":common-client")
        }
    }

    mixin {
        useLegacyMixinAp.set(false)
    }
}

val shared = listOf(":common", ":common-client").map { project(it).sourceSets.main.get().output }

dependencies {
    shared.forEach { implementation(it) }
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings(loom.layered {
        officialMojangMappings()
    })

    modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")

}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.FAIL
    from(shared)
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}
