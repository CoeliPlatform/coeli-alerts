pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        // The architecture-check plugin's dependencies.
        mavenCentral()
        // The architecture-check plugin. GitHub Packages asks for a token with read:packages even to read:
        // GitHubPackagesUsername and GitHubPackagesPassword in ~/.gradle/gradle.properties.
        maven("https://maven.pkg.github.com/agilogy/architecture-check") {
            name = "GitHubPackages"
            credentials(PasswordCredentials::class)
            content { includeGroupByRegex("""cat\.coeli(\..*)?""") }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "coeli-alerts"

fun modulesIn(directory: File): List<File> =
    directory.listFiles().orEmpty().filter { it.isDirectory && it.resolve("build.gradle.kts").isFile }

// An aggregate's modules live in aggregates/<aggregate>/<part> and are named <aggregate>-<part>.
val modules: Map<String, File> =
    listOf("apps", "libraries").flatMap { modulesIn(rootDir.resolve(it)) }.associateBy { it.name } +
        rootDir.resolve("aggregates").listFiles().orEmpty().flatMap { aggregate ->
            modulesIn(aggregate).map { "${aggregate.name}-${it.name}" to it }
        }

modules.forEach { (name, directory) ->
    include(name)
    project(":$name").projectDir = directory
}
