package dev.fabricio.pix.mcp;

import io.quarkiverse.mcp.server.Tool;

import java.util.List;


public class CidadesTools {

    @Tool(name = "getCidades", description = "lista cidades do interior de sp")
    public List<String> getCidades() {
        return List.of("Serrana", "Cravinhos");
    }
}
