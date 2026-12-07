package com.ulix11.cyberinsight_explorer.model;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.Column;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class AtaqueCiberneticoTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void temVinteEOitoAtributosComTextEDeletedAtAnulavel() throws NoSuchFieldException {
        EntityType<AtaqueCibernetico> entityType =
                entityManager.getMetamodel().entity(AtaqueCibernetico.class);

        Set<String> nomesAtributos = entityType.getAttributes().stream()
                .map(Attribute::getName)
                .collect(Collectors.toSet());

        assertThat(nomesAtributos).containsExactlyInAnyOrder(
                "id",
                "hash",
                "timestamp",
                "sourceIp",
                "destinationIp",
                "sourcePort",
                "destinationPort",
                "protocol",
                "packetLength",
                "packetType",
                "trafficType",
                "payloadData",
                "malwareIndicators",
                "anomalyScores",
                "alertsWarnings",
                "attackType",
                "attackSignature",
                "actionTaken",
                "severityLevel",
                "userInformation",
                "deviceInformation",
                "networkSegment",
                "geoLocationData",
                "proxyInformation",
                "firewallLogs",
                "idsIpsAlerts",
                "logSource",
                "deletedAt"
        );

        Table table = AtaqueCibernetico.class.getAnnotation(Table.class);
        assertThat(table).isNotNull();
        assertThat(table.name()).isEqualTo("ataque_cibernetico");
        assertThat(table.uniqueConstraints())
                .extracting(UniqueConstraint::name)
                .contains("uk_ataque_hash");

        Field payloadField = AtaqueCibernetico.class.getDeclaredField("payloadData");
        assertThat(payloadField.getAnnotation(Column.class).columnDefinition()).isEqualToIgnoringCase("TEXT");

        Field deviceField = AtaqueCibernetico.class.getDeclaredField("deviceInformation");
        assertThat(deviceField.getAnnotation(Column.class).columnDefinition()).isEqualToIgnoringCase("TEXT");

        Field deletedAtField = AtaqueCibernetico.class.getDeclaredField("deletedAt");
        Column deletedAtColumn = deletedAtField.getAnnotation(Column.class);
        assertThat(deletedAtColumn).isNotNull();
        assertThat(deletedAtColumn.name()).isEqualTo("deleted_at");
        assertThat(deletedAtColumn.nullable()).isTrue();
    }

    @Test
    void persisteELeTextosLongosSemTruncamentoEDeletedAt() {
        String payloadLongo = "Linha 1 do payload\n" + "X".repeat(420);
        String deviceLongo = "Mozilla/5.0 " + "Y".repeat(380);

        AtaqueCibernetico ativo = criarRegistroBase("hash-ativo-001", payloadLongo, deviceLongo, null);
        LocalDateTime excluidoEm = LocalDateTime.of(2026, 12, 7, 10, 30, 0);
        AtaqueCibernetico excluido = criarRegistroBase("hash-excluido-002", "curto", "curto", excluidoEm);

        entityManager.persist(ativo);
        entityManager.persist(excluido);
        entityManager.flush();
        entityManager.clear();

        AtaqueCibernetico lidoAtivo = entityManager.find(AtaqueCibernetico.class, ativo.getId());
        AtaqueCibernetico lidoExcluido = entityManager.find(AtaqueCibernetico.class, excluido.getId());

        assertThat(lidoAtivo.getPayloadData()).isEqualTo(payloadLongo);
        assertThat(lidoAtivo.getDeviceInformation()).isEqualTo(deviceLongo);
        assertThat(lidoAtivo.getDeletedAt()).isNull();
        assertThat(lidoExcluido.getDeletedAt()).isEqualTo(excluidoEm);
    }

    private static AtaqueCibernetico criarRegistroBase(
            String hash, String payloadData, String deviceInformation, LocalDateTime deletedAt) {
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
        ataque.setPayloadData(payloadData);
        ataque.setMalwareIndicators("IoC Detected");
        ataque.setAnomalyScores(28.67);
        ataque.setAlertsWarnings("");
        ataque.setAttackType("Malware");
        ataque.setAttackSignature("Known Pattern B");
        ataque.setActionTaken("Logged");
        ataque.setSeverityLevel("Low");
        ataque.setUserInformation("Reyansh Dugal");
        ataque.setDeviceInformation(deviceInformation);
        ataque.setNetworkSegment("Segment A");
        ataque.setGeoLocationData("Jamshedpur, Sikkim");
        ataque.setProxyInformation("150.9.97.135");
        ataque.setFirewallLogs("Log Data");
        ataque.setIdsIpsAlerts("");
        ataque.setLogSource("Server");
        ataque.setDeletedAt(deletedAt);
        return ataque;
    }
}
