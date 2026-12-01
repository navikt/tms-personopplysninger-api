import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    kotlin("jvm").version(managed.versions.kotlin)

    alias(managed.plugins.graphql)

    alias(managed.plugins.tms.jarBundling)

    application
}

kotlin {
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    maven("https://packages.confluent.io/maven")
    maven {
        url = uri("https://github-package-registry-mirror.gc.nav.no/cached/maven-release")
    }
    mavenLocal()
}

dependencies {
    implementation(managed.bundles.ktorClient)
    implementation(managed.bundles.ktorServer)
    implementation(managed.bundles.jackson)
    implementation(managed.bundles.logback)

    implementation(libs.graphql.client)
    implementation(libs.graphql.ktorClient)
    implementation(managed.caffeine)
    implementation(managed.kotlinLogging)
    implementation(managed.kotlinx.coroutines)
    implementation(managed.ktor.server.cors)
    implementation(managed.ktor.server.defaultHeaders)
    implementation(managed.ktor.serialization.jackson)
    implementation(managed.tms.ktorTokenSupport.entraId.fetcher)
    implementation(managed.tms.ktorTokenSupport.userToken.verification)
    implementation(managed.tms.ktorTokenSupport.userToken.exchange)
    implementation(managed.tms.commonLib.metrics)
    implementation(managed.tms.commonLib.teamLogger)
    implementation(managed.tms.commonLib.utils)
    implementation(managed.prometheus.metricsCore)

    testImplementation(managed.bundles.junit)
    testImplementation(managed.bundles.kotest)
    testImplementation(managed.mockk)
    testImplementation(managed.ktor.test.clientMock)
    testImplementation(managed.ktor.test.server)
    testImplementation(managed.tms.ktorTokenSupport.userToken.verificationMock)
}

application {
    mainClass.set("no.nav.tms.personopplysninger.api.ApplicationKt")
}

tasks {
    withType<Test> {
        useJUnitPlatform()
        testLogging {
            exceptionFormat = TestExceptionFormat.FULL
            events("passed", "skipped", "failed")
        }
    }
}

graphql {
    client {
        sdlEndpoint = "https://navikt.github.io/pdl/pdl-api-sdl.graphqls"
        packageName = "no.nav.pdl.generated.dto"
        queryFileDirectory = "${project.projectDir.absolutePath}/src/main/resources/graphql"
    }
}
