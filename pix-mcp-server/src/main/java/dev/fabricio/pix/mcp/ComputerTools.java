package dev.fabricio.pix.mcp;


import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import jakarta.inject.Inject;

import java.util.List;

public class ComputerTools {

    @Inject
    ComputerRepository computerRepository;

    @Tool(name = "componentsComputer",
        description = "listas components port tipo de computador",
        structuredContent = true)
    public List<String> getByComponentsType(@ToolArg(description = "string com o tipo") final String type) {
        return computerRepository.getComponentsByType(type);
    }
}
