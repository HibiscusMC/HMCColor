plugins {
    id("java")
    alias(libs.plugins.lombok)
    alias(libs.plugins.shadow)
    alias(libs.plugins.run.paper)
    alias(libs.plugins.paperweight)
}

group = "com.hibiscusmc.hmccolor"
version = "3.0.0"

val serverVersion = libs.versions.minecraft.get()
val serverSnapshot = "build.+"

repositories {
    maven("https://repo.hibiscusmc.com/releases/")
    maven("https://repo.hypox.studio/releases/")

    maven("https://repo.papermc.io/repository/maven-public/")
    mavenLocal {
        content {
            includeGroup("xyz.xenondevs.invui")
        }
    }
    maven("https://repo.xenondevs.xyz/releases")

    mavenCentral()
}

dependencies {
    // PaperMC
    paperweight.paperDevBundle("$serverVersion.$serverSnapshot")

    // Inject
    implementation(libs.inject)
    // Command-Flow
    implementation(libs.commandflow.bukkit.commandmap) {
        exclude("net.kyori")
    }

    // InvUI
    implementation(libs.invui)

    // hx-config
    implementation(libs.hx.config.yaml)

    // HibiscusCommons
    compileOnly(libs.hibiscus.commons)

    // Testing
    testImplementation(libs.paper.api)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

lombok {
    version = libs.versions.lombok.asProvider()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }

    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks {
    jar {
        enabled = false
    }

    shadowJar {
        archiveBaseName.set(project.name)
        archiveVersion.set(version(project.version.toString()))
        archiveClassifier.set("")

        val main = "${rootProject.group}.libs"

        relocate("xyz.xenondevs.invui", "$main.invui")
        relocate("team.unnamed.inject", "$main.inject")
        relocate("team.unnamed.commandflow", "$main.commandflow")
        relocate("team.hypox.config", "$main.config")

        exclude("org/jetbrains/**", "org/intellij/**", "org/jspecify/**", "colors.bin", "META-INF/*.kotlin_module")
    }

    build {
        dependsOn(shadowJar)
    }

    test {
        useJUnitPlatform()
    }

    runServer {
        downloadPlugins {
            url("https://repo.hibiscusmc.com/releases/me/lojosho/HibiscusCommons/${libs.versions.hibiscus.commons.get()}/HibiscusCommons-${libs.versions.hibiscus.commons.get()}.jar")
        }

        minecraftVersion(serverVersion)
    }

    processResources {
        filteringCharset = "UTF-8"

        filesMatching("paper-plugin.yml") {
            expand(
                "project" to project,
                "serverVersion" to serverVersion
            )
        }
    }
}

// dev builds carry the commit, RELEASE=1 builds the plain version
fun version(ver: String): Provider<String> {
    if ((System.getenv("RELEASE") ?: "").isNotEmpty()) {
        return provider { ver }
    }

    val commit = providers.exec {
        commandLine("git", "rev-parse", "--short", "HEAD")
        isIgnoreExitValue = true
    }.standardOutput.asText.map { it.trim() }

    return commit.map { "$ver.dev.$it" }
}
