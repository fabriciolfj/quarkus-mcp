plugins {
    java
    id("io.quarkus")
}

repositories {
    mavenCentral()
    mavenLocal()
}

val quarkusPlatformGroupId: String by project
val quarkusPlatformArtifactId: String by project
val quarkusPlatformVersion: String by project

dependencies {
    implementation(enforcedPlatform("$quarkusPlatformGroupId:$quarkusPlatformArtifactId:$quarkusPlatformVersion"))

    // O quarkus-mcp-server-bom 4.0.1 da plataforma ainda aponta para o MCP Server 2.1.0,
    // que foi compilado contra Quarkus 3.x (Jackson 2 / ObjectMapperCustomizer) e quebra no build.
    // A linha 3.x do MCP Server é a compilada contra Quarkus 4.0.1 (Jackson 3).
    val mcpServerVersion = "3.0.0.Alpha1"

    // Transporte Streamable HTTP -> expõe o endpoint /mcp
    // (para Claude Desktop / IDE via processo local, troque por quarkus-mcp-server-stdio)
    implementation("io.quarkiverse.mcp:quarkus-mcp-server-http:$mcpServerVersion")
    implementation("io.quarkus:quarkus-arc")

    testImplementation("io.quarkus:quarkus-junit")
    // McpAssured: cliente MCP de teste
    testImplementation("io.quarkiverse.mcp:quarkus-mcp-server-test:$mcpServerVersion")
}

group = "dev.fabricio"
version = "1.0.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<Test> {
    systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}
