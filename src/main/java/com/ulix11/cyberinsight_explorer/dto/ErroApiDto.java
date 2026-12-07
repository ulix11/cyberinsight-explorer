package com.ulix11.cyberinsight_explorer.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Representação JSON padronizada para respostas de erro da API REST.
 */
public record ErroApiDto(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<String> detalhes) {
}
