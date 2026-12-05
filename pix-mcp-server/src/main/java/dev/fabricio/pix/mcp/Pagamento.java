package dev.fabricio.pix.mcp;

import java.time.LocalDateTime;

public record Pagamento(String endToEndId,
                        String status,
                        long valorCentavos,
                        String pagador,
                        String recebedor,
                        LocalDateTime dataHora) {
}
