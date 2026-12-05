package dev.fabricio.pix.mcp;

import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.quarkiverse.mcp.server.ToolCallException;
import jakarta.inject.Inject;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * TOOLS = ações que o modelo pode executar.
 * Não precisa registrar nada: a extensão descobre os métodos @Tool em build time
 * e gera o JSON Schema a partir dos parâmetros + @ToolArg.
 */
public class PixTools {

    private static final int PRAZO_MAXIMO_ESTORNO_DIAS = 80;

    @Inject
    PixRepository repository;

    public record StatusPix(String endToEndId, String status, long valorCentavos, String dataHora) {
    }

    @Tool(name = "consultar_status_pix",
            description = "Consulta status, valor e data de uma transação PIX pelo endToEndId",
            structuredContent = true)
    StatusPix consultarStatus(
            @ToolArg(description = "Identificador endToEndId do PIX, começa com 'E' e tem 32 caracteres")
            String endToEndId) {

        final var id = normalizarEndToEndId(endToEndId);

        return repository.findByEndToEndId(id)
                .map(p -> new StatusPix(p.endToEndId(), p.status(), p.valorCentavos(), p.dataHora().toString()))
                // Erro de NEGÓCIO -> volta como isError=true; o LLM lê a mensagem e se corrige
                .orElseThrow(() -> new ToolCallException("PIX não encontrado: " + id));
    }

    @Tool(name = "solicitar_estorno_pix",
            description = "Abre uma solicitação de estorno (MED) para um PIX. Só aceita PIX LIQUIDADO e dentro do prazo.")
    String solicitarEstorno(
            @ToolArg(description = "endToEndId do PIX original") String endToEndId,
            @ToolArg(description = "Motivo do estorno: FRAUDE ou FALHA_OPERACIONAL") String motivo) {

        final var id = normalizarEndToEndId(endToEndId);
        motivo = motivo == null ? null : motivo.trim().toUpperCase();

        var pagamento = repository.findByEndToEndId(id)
                .orElseThrow(() -> new ToolCallException("PIX não encontrado: " + id));

        if (!"LIQUIDADO".equals(pagamento.status())) {
            throw new ToolCallException("Estorno negado: PIX está " + pagamento.status() + ", só LIQUIDADO é elegível");
        }

        var dias = Duration.between(pagamento.dataHora(), LocalDateTime.now()).toDays();

        if (dias > PRAZO_MAXIMO_ESTORNO_DIAS) {
            throw new ToolCallException("Estorno negado: PIX tem " + dias + " dias, prazo máximo é "
                    + PRAZO_MAXIMO_ESTORNO_DIAS);
        }

        if (!"FRAUDE".equals(motivo) && !"FALHA_OPERACIONAL".equals(motivo)) {
            throw new ToolCallException("Motivo inválido: use FRAUDE ou FALHA_OPERACIONAL");
        }

        return "Estorno solicitado. Protocolo: " + repository.abrirEstorno(id, motivo);
    }

    /**
     * Seja tolerante com o que vem do LLM: ele pode mandar espaços, aspas ou quebras de linha.
     * Normalize o que é seguro normalizar; recuse o resto com uma mensagem que AJUDE o modelo
     * a se corrigir (o que recebeu, o tamanho, o que era esperado).
     */
    private String normalizarEndToEndId(String endToEndId) {
        if (endToEndId == null || endToEndId.isBlank()) {
            throw new ToolCallException("endToEndId não informado. Peça o identificador ao usuário.");
        }
        var id = endToEndId.replaceAll("[\\s\"']", "");
        if (!id.startsWith("E") || id.length() != 32) {
            throw new ToolCallException("endToEndId inválido: recebido '" + id + "' com " + id.length()
                    + " caracteres; esperado 32 caracteres começando com 'E'. "
                    + "Copie o identificador exatamente como o usuário escreveu.");
        }
        return id;
    }
}