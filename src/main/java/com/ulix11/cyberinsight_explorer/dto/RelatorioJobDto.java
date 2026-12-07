package com.ulix11.cyberinsight_explorer.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Estado completo e resultado de um job de relatório assíncrono.
 */
public record RelatorioJobDto(
        String jobId,
        RelatorioStatus status,
        LocalDateTime criadoEm,
        LocalDateTime concluidoEm,
        long totalRegistros,
        List<EstatisticaAtaqueDto> estatisticas,
        List<AtaqueResponseDto> registros,
        String mensagemErro) {
}
