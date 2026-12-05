package dev.fabricio.pix.mcp;

import io.quarkiverse.mcp.server.test.McpAssured;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class PixToolsTest {

    @Test
    void deveConsultarPixExistente() {
        McpAssured.newConnectedStreamableClient()
                .when()
                .toolsCall("consultar_status_pix",
                        Map.of("endToEndId", "E00000000202612041000AAAAAAAAAAA"),
                        r -> {
                            assertFalse(r.isError());
                            // structuredContent=true: no MCP Server 3.x o resultado vem só em structuredContent
                            assertTrue(String.valueOf(r.structuredContent()).contains("LIQUIDADO"));
                        })
                .thenAssertResults();
    }

    @Test
    void deveRetornarErroDeNegocioParaIdInvalido() {
        McpAssured.newConnectedStreamableClient()
                .when()
                .toolsCall("consultar_status_pix", Map.of("endToEndId", "X123"), r -> {
                    // ToolCallException NÃO é erro de protocolo: é um resultado com isError=true
                    assertTrue(r.isError());
                    assertTrue(r.content().get(0).asText().text().contains("inválido"));
                })
                .thenAssertResults();
    }

    @Test
    void deveNegarEstornoForaDoPrazo() {
        McpAssured.newConnectedStreamableClient()
                .when()
                .toolsCall("solicitar_estorno_pix",
                        Map.of("endToEndId", "E00000000202609011000CCCCCCCCCCC", "motivo", "FRAUDE"),
                        r -> {
                            assertTrue(r.isError());
                            assertTrue(r.content().get(0).asText().text().contains("prazo"));
                        })
                .thenAssertResults();
    }
}
