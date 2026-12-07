package com.ulix11.cyberinsight_explorer.dto;

/**
 * Projeção agregada de estatísticas por tipo de ataque sobre registros ativos.
 */
public record EstatisticaAtaqueDto(
        String attackType,
        long quantidade,
        double mediaAnomalyScores) {
}
