plugins {
    java
    id("xyz.jpenilla.run-paper") version "3.2.0"
}

val minecraftVersion = providers.gradleProperty("minecraftVersion").get()
val paperBuild = providers.gradleProperty("paperBuild").get()
val packetEventsVersion = providers.gradleProperty("packetEventsVersion").get()

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-releases/")
}

dependencies {
    // Both are provided by the server at runtime, so neither ends up in our jar.
    compileOnly("io.papermc.paper:paper-api:$minecraftVersion.build.$paperBuild-stable")
    compileOnly("com.github.retrooper:packetevents-spigot:$packetEventsVersion")

    testImplementation("io.papermc.paper:paper-api:$minecraftVersion.build.$paperBuild-stable")
    testImplementation("com.github.retrooper:packetevents-spigot:$packetEventsVersion")
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.compilerArgs.addAll(listOf("-Xlint:all,-processing,-classfile", "-Werror"))
    }

    processResources {
        val values = mapOf("version" to project.version, "minecraftVersion" to minecraftVersion)
        inputs.properties(values)
        filesMatching("plugin.yml") { expand(values) }
    }

    jar {
        from("LICENSE")
    }

    test {
        useJUnitPlatform()
    }

    // Gives a new test server our settings, and never overwrites existing ones.
    val prepareTestServer = register<Copy>("prepareTestServer") {
        val existing = layout.projectDirectory.file("run/server.properties").asFile
        from("dev/server.properties")
        into("run")
        onlyIf("run/server.properties doesn't exist yet") { !existing.exists() }
        doNotTrackState("the running server keeps files in run/ locked")
    }

    // Local test server with 27AC and PacketEvents installed. Files go in run/.
    runServer {
        dependsOn(prepareTestServer)
        minecraftVersion(minecraftVersion)
        build(paperBuild.toInt())
        downloadPlugins {
            modrinth("packetevents", "$packetEventsVersion+spigot")
        }
    }
}
