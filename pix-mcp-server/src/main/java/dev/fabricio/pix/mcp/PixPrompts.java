package dev.fabricio.pix.mcp;

import io.quarkiverse.mcp.server.Prompt;
import io.quarkiverse.mcp.server.PromptArg;
import io.quarkiverse.mcp.server.PromptMessage;
import io.quarkiverse.mcp.server.TextContent;

/**
 * PROMPTS = templates reutilizáveis que o servidor oferece ao cliente.
 * Quem conhece o domínio (o dono do serviço PIX) escreve o prompt uma vez.
 */
public class PixPrompts {

    @Prompt(name = "analisar_contestacao",
            description = "Analisa se uma contestação de PIX é elegível para estorno")
    PromptMessage analisarContestacao(
            @PromptArg(name = "endToEndId", description = "endToEndId do PIX contestado") String endToEndId) {

        return PromptMessage.withUserRole(new TextContent("""
                Consulte o PIX %s com a tool consultar_status_pix,
                leia o resource pix://politicas/estorno e diga se o estorno é elegível,
                justificando com base na política. Não abra o estorno sem confirmação.
                """.formatted(endToEndId)));
    }
}
