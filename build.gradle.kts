plugins { java }

group = property("maven_group")!!
version = property("mod_version")!!
val mc = property("minecraft_version")
val modVersion = "$mc-$version"
val libraries = layout.buildDirectory.dir("112lib")
val dependencies112 = file("legacy/tools/dependencies.txt").readLines().map {
    libraries.get().file(it.split(" ")[1])
}
val prepareApi by tasks.registering(Exec::class) {
    inputs.dir("legacy/tools")
    outputs.file("build/api112.jar")
    outputs.files(dependencies112)
    commandLine("python", "legacy/tools/prepare.py")
}

val generateVersion by tasks.registering {
    inputs.property("version", modVersion)
    val output = layout.buildDirectory.file("generated/version/ModVersion.java")
    outputs.file(output)
    doLast {
        require(modVersion.matches(Regex("[0-9A-Za-z.+_-]+")))
        output.get().asFile.apply {
            parentFile.mkdirs()
            writeText("package mycraft.yuyears.neofavoriteitems.legacy;\n" +
                "final class ModVersion { static final String VALUE = \"$modVersion\"; }\n")
        }
    }
}

sourceSets.main {
    java.setSrcDirs(listOf("legacy/src/main/java", "build/generated/version"))
    resources.setSrcDirs(listOf("legacy/src/main/resources"))
}
sourceSets.test { java.setSrcDirs(listOf("legacy/src/test/java")) }

dependencies {
    compileOnly(files("build/api112.jar"))
    testImplementation(files(libraries.get().file("netty-all-4.1.9.Final.jar")))
    compileOnly(files(dependencies112.filterNot {
        it.asFile.name in setOf("client.jar", "forge.jar", "asm-9.7.1.jar", "asm-commons-9.7.1.jar")
    }))
}

tasks.compileJava {
    dependsOn(prepareApi, generateVersion)
    source("common/src/main/java/mycraft/yuyears/neofavoriteitems/application/ItemLockTransfer.java")
}
tasks.withType<JavaCompile>().configureEach {
    options.release.set(8)
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-proc:none", "-Xlint:-options"))
}

tasks.processResources {
    inputs.property("version", modVersion)
    filesMatching("mcmod.info") { expand("version" to modVersion) }
    from("LICENSE")
}

tasks.jar {
    archiveFileName.set("${project.property("archives_base_name")}-$mc-forge-$version.jar")
    manifest.attributes(
        "FMLCorePlugin" to "mycraft.yuyears.neofavoriteitems.bootstrap.Loading",
        "FMLCorePluginContainsFMLMod" to "true"
    )
}
val packageMod by tasks.registering(Sync::class) {
    from(tasks.jar)
    into(layout.buildDirectory.dir("result"))
}
val checkRules by tasks.registering(JavaExec::class) {
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("LegacyRulesCheck")
    enableAssertions = true
}
tasks.check { dependsOn(checkRules) }
tasks.build { dependsOn(packageMod) }
