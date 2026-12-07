package com.ulix11.cyberinsight_explorer.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import org.junit.jupiter.api.Test;

class HashAtaqueTest {

    private final HashAtaque hashAtaque = new HashAtaque();

    @Test
    void geraHashDeterministicoEAlteradoQuandoCampoMuda() {
        AtaqueCibernetico a1 = criarAtaqueReferencia();
        AtaqueCibernetico a2 = criarAtaqueReferencia();

        String h1 = hashAtaque.calcular(a1);
        String h2 = hashAtaque.calcular(a2);

        assertThat(h1).hasSize(64).matches("[0-9a-f]{64}");
        assertThat(h1).isEqualTo(h2);

        a2.setProtocol("TCP");
        assertThat(hashAtaque.calcular(a2)).isNotEqualTo(h1);
    }

    @Test
    void distingueConcatenacaoAmbiguaComSeparadorUnitSeparator() {
        String hash1 = hashAtaque.calcular(List.of("ab", "c"));
        String hash2 = hashAtaque.calcular(List.of("a", "bc"));

        assertThat(hash1).hasSize(64);
        assertThat(hash2).hasSize(64);
        assertThat(hash1).isNotEqualTo(hash2);
    }

    @Test
    void geraMesmoHashDoProjeto1() throws Exception {
        AtaqueCibernetico ataque = criarAtaqueReferencia();
        String esperadoProjeto1 = sha256Hex(String.join("\u001f",
                "2023-05-30 06:33:58",
                "103.216.15.12",
                "84.9.164.252",
                "31225",
                "17616",
                "ICMP",
                "503",
                "Data",
                "HTTP",
                "Aqui vai um payload de exemplo",
                "IoC Detected",
                "28.67",
                "",
                "Malware",
                "Known Pattern B",
                "Logged",
                "Low",
                "Reyansh Dugal",
                "Mozilla/5.0 (compatible; MSIE 8.0; Windows NT 6.2; Trident/5.0)",
                "Segment A",
                "Jamshedpur, Sikkim",
                "150.9.97.135",
                "Log Data",
                "",
                "Server"));

        assertThat(hashAtaque.calcular(ataque)).isEqualTo(esperadoProjeto1);
    }

    private static String sha256Hex(String texto) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(texto.getBytes(StandardCharsets.UTF_8)));
    }

    private static AtaqueCibernetico criarAtaqueReferencia() {
        AtaqueCibernetico ataque = new AtaqueCibernetico();
        ataque.setTimestamp(LocalDateTime.of(2023, 5, 30, 6, 33, 58));
        ataque.setSourceIp("103.216.15.12");
        ataque.setDestinationIp("84.9.164.252");
        ataque.setSourcePort(31225);
        ataque.setDestinationPort(17616);
        ataque.setProtocol("ICMP");
        ataque.setPacketLength(503);
        ataque.setPacketType("Data");
        ataque.setTrafficType("HTTP");
        ataque.setPayloadData("Aqui vai um payload de exemplo");
        ataque.setMalwareIndicators("IoC Detected");
        ataque.setAnomalyScores(28.67);
        ataque.setAlertsWarnings("");
        ataque.setAttackType("Malware");
        ataque.setAttackSignature("Known Pattern B");
        ataque.setActionTaken("Logged");
        ataque.setSeverityLevel("Low");
        ataque.setUserInformation("Reyansh Dugal");
        ataque.setDeviceInformation("Mozilla/5.0 (compatible; MSIE 8.0; Windows NT 6.2; Trident/5.0)");
        ataque.setNetworkSegment("Segment A");
        ataque.setGeoLocationData("Jamshedpur, Sikkim");
        ataque.setProxyInformation("150.9.97.135");
        ataque.setFirewallLogs("Log Data");
        ataque.setIdsIpsAlerts("");
        ataque.setLogSource("Server");
        return ataque;
    }
}
