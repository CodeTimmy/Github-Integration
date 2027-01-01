plugins {
    kotlin("jvm") version "2.3.20"  // 2.2.x caps at 24; 2.3.20+ supports 25
    java
}

repositories {
    maven(url = "https://repo.papermc.io/repository/maven-public/") {
        name = "papermc"
    }
}

dependencies {
    implementation("io.papermc.paper:paper-api:26.3.build.278-stable")
    compileOnly(kotlin("stdlib")) // Now resolves because the Kotlin plugin is applied
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

kotlin {
    jvmToolchain(25)
}
