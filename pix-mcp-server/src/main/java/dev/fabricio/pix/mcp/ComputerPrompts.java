package dev.fabricio.pix.mcp;

import io.quarkiverse.mcp.server.Prompt;
import io.quarkiverse.mcp.server.PromptArg;
import io.quarkiverse.mcp.server.PromptMessage;
import io.quarkiverse.mcp.server.TextContent;

public class ComputerPrompts {

    @Prompt(name = "listarComponents", description = "marcas e modelos de components")
    PromptMessage promptMessage(@PromptArg(name = "type", description = "tipo de computador") String type) {
        return PromptMessage.withUserRole(
                new TextContent("consulte os tipos de componentes antes de sugerir quais peças utilizar %s".formatted(type)));
    }

}
