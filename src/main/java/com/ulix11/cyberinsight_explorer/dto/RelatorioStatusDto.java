package com.ulix11.cyberinsight_explorer.dto;

import java.time.LocalDateTime;

/**
 * Resposta imediata ({@code 202 Accepted}) ao agendar um relatório assíncrono.
 */
public record RelatorioStatusDto(
        String jobId,
        RelatorioStatus status,
        LocalDateTime criadoEm) {
}
