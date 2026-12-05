package dev.fabricio.pix.mcp;

import io.quarkiverse.mcp.server.RequestUri;
import io.quarkiverse.mcp.server.Resource;
import io.quarkiverse.mcp.server.TextResourceContents;

/**
 * RESOURCES = contexto somente-leitura que o cliente pode buscar.
 * Diferente de uma tool, não "faz" nada: só entrega conteúdo identificado por URI.
 */
public class PixResources {

    @Resource(uri = "pix://politicas/estorno",
              name = "politica_estorno",
              description = "Regras de elegibilidade para estorno de PIX (MED)",
              mimeType = "text/markdown")
    TextResourceContents politicaEstorno(RequestUri uri) {
        return TextResourceContents.create(uri.value(), """
                # Política de estorno PIX (MED)
                - Só transações com status LIQUIDADO
                - Prazo máximo: 80 dias após a liquidação
                - Motivos aceitos: FRAUDE, FALHA_OPERACIONAL
                - PIX PENDENTE deve ser cancelado, não estornado
                """);
    }
}
