import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml

plugins {
    java
    kotlin("jvm") version "2.4.10"
    id("com.gradleup.shadow") version "9.6.1"
    id("xyz.jpenilla.resource-factory-paper-convention") version "1.3.1"
    id("xyz.jpenilla.run-paper") version "3.0.2"
}

group = "io.github.bindglam.server"
version = "1.0.1"

val groupString = group.toString()

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/releases/")
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.1.2.build.+")
    compileOnly("me.clip:placeholderapi:2.12.3")
    compileOnly("com.github.bindglam.DatabaseLib:DatabaseLib:2.1.1")
    compileOnly("org.semver4j:semver4j:6.0.0")

    implementation("org.bstats:bstats-bukkit:3.1.0")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

kotlin {
    jvmToolchain(25)
}

paperPluginYaml {
    main = "$group.AdvancedServer"
    loader = "$group.AdvancedServerLoader"
    authors.add("bindglam")
    apiVersion = "26.1"
    dependencies {
        server(name = "PlaceholderAPI", load = PaperPluginYaml.Load.BEFORE, required = false, joinClasspath = true)
    }
}

tasks {
    runServer {
        minecraftVersion("26.1.2")

        downloadPlugins {
            modrinth("placeholderapi", "2.12.3")
        }
    }

    jar {
        finalizedBy(shadowJar)
    }

    shadowJar {
        archiveClassifier = ""

        dependencies {
            exclude(dependency("org.jetbrains:annotations"))
            exclude(dependency("org.jetbrains.kotlin:kotlin-stdlib"))
        }

        fun prefix(pattern: String) {
            relocate(pattern, "$groupString.shaded.$pattern")
        }
        prefix("org.bstats")
    }
}
