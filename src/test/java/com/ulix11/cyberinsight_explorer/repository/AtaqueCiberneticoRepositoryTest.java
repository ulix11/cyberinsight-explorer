package com.ulix11.cyberinsight_explorer.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.ulix11.cyberinsight_explorer.dto.EstatisticaAtaqueDto;
import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class AtaqueCiberneticoRepositoryTest {

    @Autowired
    private AtaqueCiberneticoRepository repository;

    @Test
    void contaTotalFisicoIncluindoRegistrosExcluidos() {
        repository.save(criarAtaque("hash-1", "DDoS", 80.0, null));
        repository.save(criarAtaque("hash-2", "Malware", 40.0, LocalDateTime.of(2026, 12, 7, 9, 0)));

        assertThat(repository.countTotalFisico()).isEqualTo(2L);
    }

    @Test
    void ocultaRegistroExcluidoLogicamenteEmFindByIdAndDeletedAtIsNull() {
        AtaqueCibernetico ativo = repository.save(criarAtaque("hash-ativo", "Malware", 20.0, null));
        AtaqueCibernetico excluido =
                repository.save(criarAtaque("hash-del", "Phishing", 90.0, LocalDateTime.now()));

        assertThat(repository.findByIdAndDeletedAtIsNull(ativo.getId())).isPresent();
        assertThat(repository.findByIdAndDeletedAtIsNull(excluido.getId())).isEmpty();
        assertThat(repository.findByIdAndDeletedAtIsNull(999999L)).isEmpty();
    }

    @Test
    void verificaDuplicidadeDeHashExcluindoProprioIdNaAtualizacao() {
        AtaqueCibernetico primeiro = repository.save(criarAtaque("hash-unico-1", "DDoS", 50.0, null));
        AtaqueCibernetico segundo = repository.save(criarAtaque("hash-unico-2", "Intrusion", 60.0, null));

        assertThat(repository.existsByHash("hash-unico-1")).isTrue();
        assertThat(repository.existsByHash("hash-inexistente")).isFalse();
        assertThat(repository.existsByHashAndIdNot("hash-unico-1", primeiro.getId())).isFalse();
        assertThat(repository.existsByHashAndIdNot("hash-unico-2", primeiro.getId())).isTrue();
        assertThat(repository.existsByHashAndIdNot("hash-unico-1", segundo.getId())).isTrue();
    }

    @Test
    void agregaEstatisticasPorTipoApenasAtivos() {
        repository.save(criarAtaque("h-ddos-1", "DDoS", 80.0, null));
        repository.save(criarAtaque("h-ddos-2", "DDoS", 60.0, null));
        repository.save(criarAtaque("h-ddos-del", "DDoS", 10.0, LocalDateTime.now()));
        repository.save(criarAtaque("h-mal-1", "Malware", 30.0, null));
        repository.save(criarAtaque("h-phish-del", "Phishing", 95.0, LocalDateTime.now()));

        List<EstatisticaAtaqueDto> estatisticas = repository.buscarEstatisticasPorTipoAtaque();

        assertThat(estatisticas).hasSize(2);
        EstatisticaAtaqueDto ddos = estatisticas.stream()
                .filter(e -> "DDoS".equals(e.attackType()))
                .findFirst()
                .orElseThrow();
        assertThat(ddos.quantidade()).isEqualTo(2L);
        assertThat(ddos.mediaAnomalyScores()).isCloseTo(70.0, within(0.001));

        EstatisticaAtaqueDto malware = estatisticas.stream()
                .filter(e -> "Malware".equals(e.attackType()))
                .findFirst()
                .orElseThrow();
        assertThat(malware.quantidade()).isEqualTo(1L);
        assertThat(malware.mediaAnomalyScores()).isCloseTo(30.0, within(0.001));
    }

    private static AtaqueCibernetico criarAtaque(
            String hash, String attackType, double anomalyScores, LocalDateTime deletedAt) {
        AtaqueCibernetico ataque = new AtaqueCibernetico();
        ataque.setHash(hash);
        ataque.setTimestamp(LocalDateTime.of(2023, 5, 30, 6, 33, 58));
        ataque.setSourceIp("103.216.15.12");
        ataque.setDestinationIp("84.9.164.252");
        ataque.setSourcePort(31225);
        ataque.setDestinationPort(17616);
        ataque.setProtocol("ICMP");
        ataque.setPacketLength(503);
        ataque.setPacketType("Data");
        ataque.setTrafficType("HTTP");
        ataque.setPayloadData("payload");
        ataque.setMalwareIndicators("");
        ataque.setAnomalyScores(anomalyScores);
        ataque.setAlertsWarnings("");
        ataque.setAttackType(attackType);
        ataque.setAttackSignature("Known Pattern B");
        ataque.setActionTaken("Logged");
        ataque.setSeverityLevel("Low");
        ataque.setUserInformation("User");
        ataque.setDeviceInformation("Device");
        ataque.setNetworkSegment("Segment A");
        ataque.setGeoLocationData("Brazil");
        ataque.setProxyInformation("");
        ataque.setFirewallLogs("");
        ataque.setIdsIpsAlerts("");
        ataque.setLogSource("Server");
        ataque.setDeletedAt(deletedAt);
        return ataque;
    }
}
