plugins {
    kotlin("jvm") version "2.4.21"
    id("com.diffplug.spotless") version "8.8.0"
}

tasks.register("newDay", NewDay::class)