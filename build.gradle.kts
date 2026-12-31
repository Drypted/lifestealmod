plugins {
    // Applies fabric-loom on 26.1+ and fabric-loom-remap on older versions.
    id("dev.kikugie.loom-back-compat")
}

base.archivesName = "lifesteal"
version = "v${sc.properties["mod.version"]}+mc-${sc.current.version}"

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    // Applies official Mojang mappings on obfuscated versions; no-op on 26.1+.
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run")
    }
}

java {
    withSourcesJar()
    sourceCompatibility = requiredJava
    targetCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        val javaVersion = requiredJava.majorVersion
        val loaderSupport = Regex("\\d+\\.\\d+").find(sc.properties["deps.fabric_loader"].toString())!!.value

        val props = mapOf(
            "id" to sc.properties["mod.id"].toString(),
            "name" to sc.properties["mod.name"].toString(),
            "version" to project.version.toString(),
            "minecraft" to sc.properties["mod.mc_compat"].toString(),
            "loader" to loaderSupport,
            "java" to javaVersion.toString()
        )

        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }
        filesMatching("*.mixins.json") { expand("java" to "JAVA_$javaVersion") }

        // 1.20.x data packs still use the plural "recipes" directory; it was renamed to
        // the singular "recipe" folder in 1.21.
        if (sc.current.parsed < "1.21") {
            from(rootProject.file("src/main/resources/data/lifesteal/recipe")) {
                into("data/lifesteal/recipes")
            }
        }
    }

    withType<Jar> {
        from(rootProject.file("LICENSE")) {
            rename { "${it}_${sc.properties["mod.id"]}" }
        }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies them to build/libs/<mod version>/"

        inputs.property("version", sc.properties["mod.version"])
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("libs/${sc.properties["mod.version"]}"))
    }
}
