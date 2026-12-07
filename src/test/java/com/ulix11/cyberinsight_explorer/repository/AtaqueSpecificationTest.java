package com.ulix11.cyberinsight_explorer.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.ulix11.cyberinsight_explorer.dto.AtaqueFiltroDto;
import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class AtaqueSpecificationTest {

    @Autowired
    private AtaqueCiberneticoRepository repository;

    @BeforeEach
    void setUp() {
        repository.save(criar("h1", LocalDateTime.of(2023, 5, 30, 6, 0),
                "10.0.0.1", "192.168.1.10", "TCP", 75.0, "DDoS", "Blocked", "High", null));
        repository.save(criar("h2", LocalDateTime.of(2023, 5, 30, 12, 0),
                "10.0.0.2", "192.168.1.20", "UDP", 25.0, "Malware", "Logged", "Low", null));
        repository.save(criar("h3", LocalDateTime.of(2023, 5, 30, 8, 0),
                "10.0.0.1", "192.168.1.10", "TCP", 80.0, "DDoS", "Blocked", "High",
                LocalDateTime.of(2026, 12, 7, 10, 0)));
    }

    @Test
    void combinaMultiplosFiltrosSobreAtivos() {
        AtaqueFiltroDto filtro = new AtaqueFiltroDto();
        filtro.setAttackType("DDoS");
        filtro.setSeverityLevel("High");
        filtro.setProtocol("TCP");
        filtro.setActionTaken("Blocked");
        filtro.setSourceIp("10.0.0.1");
        filtro.setDestinationIp("192.168.1.10");
        filtro.setDataInicio(LocalDateTime.of(2023, 5, 30, 5, 0));
        filtro.setDataFim(LocalDateTime.of(2023, 5, 30, 10, 0));
        filtro.setScoreMin(70.0);
        filtro.setScoreMax(90.0);

        List<AtaqueCibernetico> resultados = repository.findAll(AtaqueSpecification.comFiltros(filtro));

        assertThat(resultados).hasSize(1);
        assertThat(resultados.getFirst().getHash()).isEqualTo("h1");
    }

    @Test
    void retornaTodosOsAtivosQuandoFiltroVazioOuNulo() {
        assertThat(repository.findAll(AtaqueSpecification.comFiltros(null)))
                .extracting(AtaqueCibernetico::getHash)
                .containsExactlyInAnyOrder("h1", "h2");

        assertThat(repository.findAll(AtaqueSpecification.comFiltros(new AtaqueFiltroDto())))
                .extracting(AtaqueCibernetico::getHash)
                .containsExactlyInAnyOrder("h1", "h2");
    }

    @Test
    void filtraPorIntervaloDeDataEScoreNosLimites() {
        AtaqueFiltroDto filtro = new AtaqueFiltroDto();
        filtro.setDataInicio(LocalDateTime.of(2023, 5, 30, 6, 0));
        filtro.setDataFim(LocalDateTime.of(2023, 5, 30, 12, 0));
        filtro.setScoreMin(25.0);
        filtro.setScoreMax(75.0);

        List<AtaqueCibernetico> resultados = repository.findAll(AtaqueSpecification.comFiltros(filtro));

        assertThat(resultados).extracting(AtaqueCibernetico::getHash)
                .containsExactlyInAnyOrder("h1", "h2");
    }

    @Test
    void filtraPorTextosCaseInsensitiveEIpExato() {
        AtaqueFiltroDto filtro = new AtaqueFiltroDto();
        filtro.setAttackType("malware");
        filtro.setProtocol("udp");
        filtro.setSourceIp("10.0.0.2");

        List<AtaqueCibernetico> resultados = repository.findAll(AtaqueSpecification.comFiltros(filtro));

        assertThat(resultados).hasSize(1);
        assertThat(resultados.getFirst().getHash()).isEqualTo("h2");
    }

    private static AtaqueCibernetico criar(
            String hash,
            LocalDateTime timestamp,
            String sourceIp,
            String destinationIp,
            String protocol,
            double score,
            String attackType,
            String actionTaken,
            String severityLevel,
            LocalDateTime deletedAt) {
        AtaqueCibernetico a = new AtaqueCibernetico();
        a.setHash(hash);
        a.setTimestamp(timestamp);
        a.setSourceIp(sourceIp);
        a.setDestinationIp(destinationIp);
        a.setSourcePort(1000);
        a.setDestinationPort(80);
        a.setProtocol(protocol);
        a.setPacketLength(200);
        a.setPacketType("Data");
        a.setTrafficType("HTTP");
        a.setPayloadData("payload");
        a.setMalwareIndicators("");
        a.setAnomalyScores(score);
        a.setAlertsWarnings("");
        a.setAttackType(attackType);
        a.setAttackSignature("Sig");
        a.setActionTaken(actionTaken);
        a.setSeverityLevel(severityLevel);
        a.setUserInformation("User");
        a.setDeviceInformation("Device");
        a.setNetworkSegment("Segment A");
        a.setGeoLocationData("Brazil");
        a.setProxyInformation("");
        a.setFirewallLogs("");
        a.setIdsIpsAlerts("");
        a.setLogSource("Server");
        a.setDeletedAt(deletedAt);
        return a;
    }
}
