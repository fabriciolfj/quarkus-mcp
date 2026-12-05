package dev.fabricio.pix.client;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.mcp.runtime.McpToolBox;

/**
 * AI Service: o LLM recebe automaticamente as tools descobertas no servidor MCP "pix".
 * Repare: NENHUMA descrição de tool, schema ou client HTTP é escrito aqui.
 * Tudo vem do servidor via tools/list.
 */
@RegisterAiService
@SystemMessage("""
        Você é um analista de atendimento de pagamentos PIX.
        Use SEMPRE as ferramentas disponíveis para consultar dados; nunca invente status ou valores.
        Antes de solicitar estorno, leia a política em pix://politicas/estorno.
        Valores vêm em centavos: converta para reais na resposta.
        Responda em português, de forma objetiva.
        """)
public interface AssistentePix {

    @McpToolBox("pix")
    String responder(@UserMessage String pergunta);
}
