import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml

plugins {
    java
    kotlin("jvm") version "2.4.10"
    id("xyz.jpenilla.resource-factory-paper-convention") version "1.3.1"
    id("xyz.jpenilla.run-paper") version "3.0.2"
}

group = "io.github.bindglam.server"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/releases/")
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.2.build.+")
    compileOnly("me.clip:placeholderapi:2.12.3")
    compileOnly("com.github.bindglam.DatabaseLib:DatabaseLib:2.1.1")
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
    apiVersion = "26.2"
    dependencies {
        server(name = "PlaceholderAPI", load = PaperPluginYaml.Load.BEFORE, required = false, joinClasspath = true)
    }
}

tasks {
    runServer {
        minecraftVersion("26.1.2")
    }
}
