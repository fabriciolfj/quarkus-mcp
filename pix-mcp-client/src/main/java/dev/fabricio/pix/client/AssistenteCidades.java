package dev.fabricio.pix.client;

import dev.langchain4j.service.SystemMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.mcp.runtime.McpToolBox;

@RegisterAiService
@SystemMessage("""
        voce e um especialista em censo, aonde consegui listar/pesquisar cidades e dados da mesma como:
                total de populacao, renda per-capita e etc""")
public interface AssistenteCidades {

    @McpToolBox("cidades")
    String response(final String question);
}
