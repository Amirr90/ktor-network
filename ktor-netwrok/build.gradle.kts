plugins {
    id("java-library")
    alias(libs.plugins.jetbrains.kotlin.jvm)
    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.20"
    id("maven-publish")

}
java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
    }
}

group = "com.amir-ktor"
version = "1.0.0"


dependencies {
    val ktorVersion = "3.0.0"
    val coroutinesVersion = "1.9.0"

    // expose only through core-network
    api("io.ktor:ktor-client-core:$ktorVersion")
    api("io.ktor:ktor-client-okhttp:$ktorVersion")
    api("io.ktor:ktor-client-content-negotiation:$ktorVersion")
    api("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
    api("io.ktor:ktor-client-logging:$ktorVersion")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")


}

/*publishing {
    publications {
        create<MavenPublication>("release") {
            groupId = "com.amir.ktor-network"        // 👈 your package group
            artifactId = "core-network"    // 👈 module name
            version = "1.0.0"              // 👈 library version

            from(components["java"]) // or components["release"] if Android library

            pom {
                name.set("Core Network")
                description.set("Reusable Kotlin networking module using Ktor.")
                url.set("https://github.com/yourname/yourrepo") // optional
                licenses {
                    license {
                        name.set("Apache License 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0")
                    }
                }
                developers {
                    developer {
                        id.set("Aamirr90")
                        name.set("Mohd_Amir_Khan")
                        email.set("aamirr.1232@gmail.com")
                    }
                }
            }
        }
    }

    repositories {
        maven {
            name = "local"
            url = uri("${rootProject.buildDir}/repo") // ✅ local maven repo
        }
    }
}*/


afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["java"])
                groupId = "com.amir-ktor"
                artifactId = "ktor-netwrok"
                version = "1.0.0"
            }
        }
    }
}


