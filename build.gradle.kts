
plugins {
    id("com.gtnewhorizons.gtnhconvention")
}
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (
            requested.group == "com.github.GTNewHorizons" &&
            requested.name == "GTNHLib"
        ) {
            useVersion("0.9.41")
            because("Use the GTNHLib version compatible with GT5 5.09.51.482")
        }
    }
}
