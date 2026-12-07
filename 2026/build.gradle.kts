plugins {
  kotlin("jvm")
  id("com.diffplug.spotless")
}

repositories {
  mavenCentral()
}

dependencies {
  implementation(project(":util"))

  // Day 7
  implementation("tools.aqua:z3-turnkey:5.3.3")
}

spotless {
  kotlin {
    ktlint("1.8.0")
  }
}
