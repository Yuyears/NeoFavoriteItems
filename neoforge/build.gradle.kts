plugins {
    id("dev.architectury.loom")
    id("architectury-plugin")
}

architectury {
    platformSetupLoomIde()
    neoForge()
}

configurations.configureEach {
    exclude(group = "net.fabricmc", module = "fabric-log4j-util")
    // 排除 Fabric API，避免编译时找不到 EnvType 类的警告
    exclude(group = "net.fabricmc.fabric-api")
}

val shared = listOf(":common", ":common-client").map { project(it).sourceSets.main.get().output }

// NeoForge discovers development mod roots separately from the runtime classpath.
loom.mods {
    create("neo_favorite_items") {
        sourceSet(sourceSets.main.get())
        sourceSet("main", ":common")
        sourceSet("main", ":common-client")
    }
}

dependencies {
    shared.forEach { implementation(it) }
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings(loom.layered {
        officialMojangMappings()
    })

    add("neoForge", "net.neoforged:neoforge:${property("neoforge_version")}")
    compileOnly("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.FAIL
    from(shared)
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand("version" to project.version)
    }
}

// 设置 Java 编译编码为 UTF-8，避免中文注释乱码
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
