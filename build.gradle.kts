import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import java.time.ZonedDateTime

version = "night-of-nights"
group = "nitoribot"
description = "NitoriBot"
plugins {
    kotlin("jvm") version "2.3.10"
    id("maven-publish")
}

kotlin {
    jvmToolchain(25)
}

repositories {
    mavenCentral()
    maven("https://repo.opencollab.dev/maven-releases/")
    maven("https://repo.opencollab.dev/maven-snapshots/")
    maven("https://jitpack.io/")
    maven("https://repo.opencollab.dev/main/")
    maven("https://maven.maxhenkel.de/repository/public/")
    maven("https://central.sonatype.com/repository/maven-snapshots")
    maven("https://code.chipmunk.land/api/packages/kaboomstandardsorganization/maven/")
    maven {
        url = uri("https://gitlab.nexusrealms.de/api/v4/projects/35/packages/maven")
        name = "gitlab-maven"
    }
}

dependencies {
    implementation("org.geysermc.mcprotocollib:protocol:26.3-SNAPSHOT")
    implementation("ch.qos.logback:logback-classic:1.6.6")
    implementation("org.slf4j:slf4j-api:2.0.20")
    implementation("org.yaml:snakeyaml:2.7")
    implementation("net.kyori:adventure-text-serializer-ansi:5.2.0")
    implementation("net.kyori:adventure-text-serializer-plain:5.2.0")
    implementation("net.kyori:adventure-text-serializer-legacy:5.2.0")
    implementation("net.kyori:adventure-text-serializer-gson:5.2.0")
    implementation("net.kyori:adventure-text-minimessage:5.2.0")
    implementation("net.lenni0451:LambdaEvents:2.4.2")
    implementation("org.jline:jline:4.4.7")
    implementation("com.github.oshi:oshi-core:7.7.1")
    implementation("net.kyori:adventure-nbt:5.2.0")
    implementation("org.bouncycastle:bcprov-jdk18on:1.84")
    implementation("net.jodah:expiringmap:0.5.11")
    implementation("org.apache.commons:commons-compress:1.28.0")
    implementation("io.github.wasabithumb:jtoml-configurate:1.5.1")
    implementation("com.github.luben:zstd-jni:1.5.6-9")
    implementation("land.chipmunk.code.kaboomstandardsorganization.messaginglib:mcprotocollib:3.1.2")
    implementation("com.google.guava:guava:33.6.0-jre")
    implementation("net.dv8tion:JDA:6.7.0")
    implementation("fluxer4j:fluxer4j:1.0.4")
}

tasks.jar {
    val timeZone = ZoneId.of("America/Chicago");
    val zoneDate = ZonedDateTime.now(timeZone);
    val dateTimeFormatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy hh:mm:ss a")
    val dateTimeInfo = zoneDate.toLocalDateTime();

    manifest {
        attributes["Main-Class"] = "land.chipmunk.parker2991.nitoribot.nightofnights.Main"
        attributes("Build-Time" to dateTimeFormatter.format(dateTimeInfo))
        attributes("Enable-Native-Access" to "ALL-UNNAMED")
    }

    archiveClassifier.set("all")

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(sourceSets.main.get().output)

    dependsOn(configurations.runtimeClasspath)

    from(
        {
            exclude("META-INF/*.SF")
            exclude("META-INF/*.RSA")
            exclude("META-INF/*.DSA")
            configurations.runtimeClasspath.get().filter {
                it.name.endsWith("jar")
            }.map {
                zipTree(it)
            }
        }
    )
}
