package dev.fabricio.pix.client;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/cidades")
public class CidadesController {

    @Inject
    AssistenteCidades assistenteCidades;

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.TEXT_PLAIN)
    public ResponseDTO requestSearch(final String question) {
        var result = assistenteCidades.response(question);

        return new ResponseDTO(result);
    }
}
