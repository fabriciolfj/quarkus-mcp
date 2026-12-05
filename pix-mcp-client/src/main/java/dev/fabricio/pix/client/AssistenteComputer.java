package dev.fabricio.pix.client;

import dev.langchain4j.service.SystemMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.mcp.runtime.McpToolBox;

@RegisterAiService
@SystemMessage("""
        Voce e um especialista em hardware de computador para dar susgestoes de quais marcas boas usar para montar um pc
                """)
public interface AssistenteComputer {

    @McpToolBox("computer")
    String response(final String question);
}
