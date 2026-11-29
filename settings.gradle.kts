// Definir los repositorios de donde se descargan los plugins de Gradle
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

// Definir los repositorios de donde se descargan las librerías (solo los del proyecto)
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Nombrar el proyecto e incluir el módulo de la aplicación
rootProject.name = "ReservaEsteticaMovil"
include(":app")
