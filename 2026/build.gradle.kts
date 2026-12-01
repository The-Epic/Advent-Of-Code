plugins {
    kotlin("jvm")
    id("com.diffplug.spotless")
}

dependencies {
    implementation(project(":util"))
}

spotless {
    kotlin {
        ktlint("1.8.0")
    }
}
