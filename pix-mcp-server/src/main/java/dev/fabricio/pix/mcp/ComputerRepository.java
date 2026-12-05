package dev.fabricio.pix.mcp;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class ComputerRepository {

    private final Map<String, String> COMPONENTS = new ConcurrentHashMap<>();

    private ComputerRepository() {
        COMPONENTS.put("notebook", "memoria ram raiser");
        COMPONENTS.put("notebook", "hdd xingiling");
        COMPONENTS.put("desktop", "placa mae asus");
        COMPONENTS.put("desktop", "placa de video gforce");
    }

    public List<String> getComponentsByType(final String type) {
        return COMPONENTS.entrySet().stream().filter(v -> v.getKey().equalsIgnoreCase(type))
                .map(Map.Entry::getValue)
                .toList();
    }
}
