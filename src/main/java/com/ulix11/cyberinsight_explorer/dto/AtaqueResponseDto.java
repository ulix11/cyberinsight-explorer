package com.ulix11.cyberinsight_explorer.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import java.time.LocalDateTime;

/**
 * Representação JSON de saída de um registro de ataque cibernético.
 */
public record AtaqueResponseDto(
        Long id,
        String hash,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime timestamp,
        String sourceIp,
        String destinationIp,
        Integer sourcePort,
        Integer destinationPort,
        String protocol,
        Integer packetLength,
        String packetType,
        String trafficType,
        String payloadData,
        String malwareIndicators,
        Double anomalyScores,
        String alertsWarnings,
        String attackType,
        String attackSignature,
        String actionTaken,
        String severityLevel,
        String userInformation,
        String deviceInformation,
        String networkSegment,
        String geoLocationData,
        String proxyInformation,
        String firewallLogs,
        String idsIpsAlerts,
        String logSource,
        LocalDateTime deletedAt) {

    public static AtaqueResponseDto from(AtaqueCibernetico entity) {
        return new AtaqueResponseDto(
                entity.getId(),
                entity.getHash(),
                entity.getTimestamp(),
                entity.getSourceIp(),
                entity.getDestinationIp(),
                entity.getSourcePort(),
                entity.getDestinationPort(),
                entity.getProtocol(),
                entity.getPacketLength(),
                entity.getPacketType(),
                entity.getTrafficType(),
                entity.getPayloadData(),
                entity.getMalwareIndicators(),
                entity.getAnomalyScores(),
                entity.getAlertsWarnings(),
                entity.getAttackType(),
                entity.getAttackSignature(),
                entity.getActionTaken(),
                entity.getSeverityLevel(),
                entity.getUserInformation(),
                entity.getDeviceInformation(),
                entity.getNetworkSegment(),
                entity.getGeoLocationData(),
                entity.getProxyInformation(),
                entity.getFirewallLogs(),
                entity.getIdsIpsAlerts(),
                entity.getLogSource(),
                entity.getDeletedAt());
    }
}
