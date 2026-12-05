package dev.fabricio.pix.client;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.mcp.client.McpClient;
import io.quarkiverse.langchain4j.mcp.runtime.McpClientName;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * Uso DIRETO do McpClient, sem LLM no meio.
 * Serve para entender o protocolo: o que o servidor anuncia e o que uma chamada devolve.
 *
 * curl localhost:8080/mcp-direto/tools
 * curl localhost:8080/mcp-direto/pix/E00000000202612041000AAAAAAAAAAA
 */
@Path("/mcp-direto")
@Produces(MediaType.APPLICATION_JSON)
public class McpDiretoResource {

    @Inject
    @McpClientName("pix")
    McpClient pix;

    @Inject
    @McpClientName("computer")
    McpClient computer;

    public record ToolInfo(String nome, String descricao, String schema) {
    }

    @GET
    @Path("/tools")
    public List<ToolInfo> tools() {
        return pix.listTools().stream()
                .map((ToolSpecification t) -> new ToolInfo(t.name(), t.description(), String.valueOf(t.parameters())))
                .toList();
    }

    @GET
    @Path("/pix/{endToEndId}")
    @Produces(MediaType.TEXT_PLAIN)
    public String consultar(@PathParam("endToEndId") String endToEndId) {
        var request = ToolExecutionRequest.builder()
                .name("consultar_status_pix")
                .arguments("{\"endToEndId\":\"" + endToEndId + "\"}")
                .build();
        return String.valueOf(pix.executeTool(request));
    }

    @GET
    @Path("/computer/{type}")
    public String queryComponent(@PathParam("type") String type) {
        var request = ToolExecutionRequest.builder()
                .name("query_components")
                .arguments("{\"type\":\"" + type + "\"}")
                .build();

        return String.valueOf(computer.executeTool(request));
    }
}
