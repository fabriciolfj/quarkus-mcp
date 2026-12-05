package dev.fabricio.pix.client;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Uso via LLM: pergunta em linguagem natural -> o modelo decide quais tools MCP chamar.
 *
 * curl -X POST localhost:8080/assistente -H 'Content-Type: text/plain' \
 *   -d 'Qual o status do PIX E00000000202612041000AAAAAAAAAAA?'
 */
@Path("/assistente")
public class AssistenteResource {

    @Inject
    AssistentePix assistente;

    @POST
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.TEXT_PLAIN)
    public String perguntar(String pergunta) {
        return assistente.responder(pergunta);
    }
}
