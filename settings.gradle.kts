pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.architectury.dev/")
        maven("https://maven.minecraftforge.net/")
        maven("https://repo.spongepowered.org/repository/maven-public")
        maven("https://maven.parchmentmc.org")
    }
}

includeBuild("Modern-Industrialization") {
    dependencySubstitution {
        substitute(module("aztech:Modern-Industrialization")).using(project(":"))
    }
}
