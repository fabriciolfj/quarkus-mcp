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
    // O Quarkus LangChain4j faz parte da plataforma: o BOM abaixo fixa a versão compatível com o Quarkus 4 (LangChain4j 2.x)
    implementation(enforcedPlatform("$quarkusPlatformGroupId:quarkus-langchain4j-bom:$quarkusPlatformVersion"))

    implementation("io.quarkus:quarkus-rest")
    implementation("io.quarkus:quarkus-rest-jackson")

    // Cliente MCP (@McpToolBox, @McpClientName, McpClient)
    implementation("io.quarkiverse.langchain4j:quarkus-langchain4j-mcp")
    // LLM local via Ollama (troque por quarkus-langchain4j-openai se preferir)
    implementation("io.quarkiverse.langchain4j:quarkus-langchain4j-ollama")

    testImplementation("io.quarkus:quarkus-junit")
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
