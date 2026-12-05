package dev.fabricio.pix.mcp;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repositório em memória só para o exemplo.
 * No mundo real seria Postgres/DynamoDB ou um client para o serviço de PIX.
 */
@ApplicationScoped
public class PixRepository {

    private final Map<String, Pagamento> pagamentos = new ConcurrentHashMap<>();
    private final Map<String, String> estornos = new ConcurrentHashMap<>();

    public PixRepository() {
        salvar(new Pagamento("E00000000202612041000AAAAAAAAAAA", "LIQUIDADO", 15_000,
                "Fabricio", "Loja Alfa", LocalDateTime.now().minusDays(2)));
        salvar(new Pagamento("E00000000202612041000BBBBBBBBBBB", "PENDENTE", 4_990,
                "Fabricio", "Mercado Beta", LocalDateTime.now().minusHours(1)));
        salvar(new Pagamento("E00000000202609011000CCCCCCCCCCC", "LIQUIDADO", 120_000,
                "Fabricio", "Concessionária Gama", LocalDateTime.now().minusDays(95)));
    }

    private void salvar(Pagamento p) {
        pagamentos.put(p.endToEndId(), p);
    }

    public Optional<Pagamento> findByEndToEndId(String endToEndId) {
        return Optional.ofNullable(pagamentos.get(endToEndId));
    }

    public String abrirEstorno(String endToEndId, String motivo) {
        var protocolo = "MED-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        estornos.put(protocolo, endToEndId + "|" + motivo);
        return protocolo;
    }
}
