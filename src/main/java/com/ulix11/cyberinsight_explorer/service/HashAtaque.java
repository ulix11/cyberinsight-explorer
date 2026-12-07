package com.ulix11.cyberinsight_explorer.service;

import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Calcula o hash SHA-256 hexadecimal das 25 colunas de ataque separadas por {@code \u001f},
 * garantindo compatibilidade de deduplicação com o {@code HashRegistro} do Projeto 1.
 */
@Component
public class HashAtaque {

    private static final String SEPARADOR = "\u001f";
    private static final DateTimeFormatter FORMATTER_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String calcular(AtaqueCibernetico ataque) {
        Objects.requireNonNull(ataque, "Ataque não pode ser nulo para cálculo de hash");
        List<String> colunas = List.of(
                ataque.getTimestamp() != null ? FORMATTER_TIMESTAMP.format(ataque.getTimestamp()) : "",
                texto(ataque.getSourceIp()),
                texto(ataque.getDestinationIp()),
                numero(ataque.getSourcePort()),
                numero(ataque.getDestinationPort()),
                texto(ataque.getProtocol()),
                numero(ataque.getPacketLength()),
                texto(ataque.getPacketType()),
                texto(ataque.getTrafficType()),
                texto(ataque.getPayloadData()),
                texto(ataque.getMalwareIndicators()),
                ataque.getAnomalyScores() != null ? Double.toString(ataque.getAnomalyScores()) : "",
                texto(ataque.getAlertsWarnings()),
                texto(ataque.getAttackType()),
                texto(ataque.getAttackSignature()),
                texto(ataque.getActionTaken()),
                texto(ataque.getSeverityLevel()),
                texto(ataque.getUserInformation()),
                texto(ataque.getDeviceInformation()),
                texto(ataque.getNetworkSegment()),
                texto(ataque.getGeoLocationData()),
                texto(ataque.getProxyInformation()),
                texto(ataque.getFirewallLogs()),
                texto(ataque.getIdsIpsAlerts()),
                texto(ataque.getLogSource()));
        return calcular(colunas);
    }

    public String calcular(List<String> valores) {
        Objects.requireNonNull(valores, "Valores não podem ser nulos para cálculo de hash");
        String joined = valores.stream()
                .map(HashAtaque::texto)
                .reduce((a, b) -> a + SEPARADOR + b)
                .orElse("");
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(joined.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível", e);
        }
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private static String numero(Integer valor) {
        return valor == null ? "" : Integer.toString(valor);
    }
}
