package com.ulix11.cyberinsight_explorer.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ulix11.cyberinsight_explorer.dto.AtaqueRequestDto;
import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import com.ulix11.cyberinsight_explorer.repository.AtaqueCiberneticoRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AtaqueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AtaqueCiberneticoRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void listaAtaquesPaginadosComSucesso() throws Exception {
        salvarAtaque("h-1", "DDoS", "High", "TCP", "Blocked", "10.0.0.1", 80.0, null);
        salvarAtaque("h-2", "Malware", "Low", "UDP", "Logged", "10.0.0.2", 20.0, null);
        salvarAtaque("h-3", "DDoS", "High", "TCP", "Blocked", "10.0.0.3", 90.0, LocalDateTime.now());

        mockMvc.perform(get("/api/ataques")
                        .param("attackType", "DDoS")
                        .param("severityLevel", "High"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].hash").value("h-1"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void buscaAtaqueAtivoPorId() throws Exception {
        AtaqueCibernetico salvo =
                salvarAtaque("h-ativo", "Malware", "Medium", "ICMP", "Logged", "103.216.15.12", 28.67, null);

        mockMvc.perform(get("/api/ataques/{id}", salvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(salvo.getId()))
                .andExpect(jsonPath("$.hash").value("h-ativo"))
                .andExpect(jsonPath("$.sourceIp").value("103.216.15.12"))
                .andExpect(jsonPath("$.logSource").value("Server"))
                .andExpect(jsonPath("$.deletedAt").isEmpty());
    }

    @Test
    void retorna404ParaInexistenteOuExcluido() throws Exception {
        AtaqueCibernetico excluido =
                salvarAtaque("h-excluido", "Phishing", "Low", "TCP", "Logged", "10.0.0.9", 15.0, LocalDateTime.now());

        mockMvc.perform(get("/api/ataques/{id}", excluido.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/api/ataques/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void criaAtaqueComHashCompativel() throws Exception {
        AtaqueRequestDto request = criarRequest("103.216.15.12", "Malware");
        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/ataques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/ataques/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.hash").value(org.hamcrest.Matchers.matchesPattern("[0-9a-f]{64}")))
                .andExpect(jsonPath("$.attackType").value("Malware"));

        assertThat(repository.countTotalFisico()).isEqualTo(1L);
    }

    @Test
    void rejeitaHashDuplicadoCom409() throws Exception {
        AtaqueRequestDto request = criarRequest("103.216.15.12", "Malware");
        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/ataques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/ataques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        assertThat(repository.countTotalFisico()).isEqualTo(1L);
    }

    @Test
    void atualizaAtaqueERecalculaHash() throws Exception {
        AtaqueCibernetico salvo =
                salvarAtaque("hash-inicial", "Malware", "Low", "ICMP", "Logged", "103.216.15.12", 28.67, null);
        AtaqueRequestDto atualizado = criarRequest("10.20.30.40", "Intrusion");

        mockMvc.perform(put("/api/ataques/{id}", salvo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceIp").value("10.20.30.40"))
                .andExpect(jsonPath("$.attackType").value("Intrusion"))
                .andExpect(jsonPath("$.hash").value(org.hamcrest.Matchers.not("hash-inicial")));
    }

    @Test
    void excluiLogicamenteSemRemoverDoBanco() throws Exception {
        AtaqueCibernetico salvo =
                salvarAtaque("h-soft-del", "Malware", "Low", "ICMP", "Logged", "10.0.0.5", 12.0, null);

        mockMvc.perform(delete("/api/ataques/{id}", salvo.getId()))
                .andExpect(status().isNoContent());

        assertThat(repository.countTotalFisico()).isEqualTo(1L);
        AtaqueCibernetico persistido = repository.findById(salvo.getId()).orElseThrow();
        assertThat(persistido.getDeletedAt()).isNotNull();

        mockMvc.perform(get("/api/ataques/{id}", salvo.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void retorna400QuandoPayloadInvalido() throws Exception {
        AtaqueRequestDto invalido = criarRequest("999.0.0.1", "DDoS");
        invalido.setPacketLength(-10);

        mockMvc.perform(post("/api/ataques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detalhes", hasSize(2)));
    }

    @Test
    void retorna400ParaIntervaloDeFiltroInvalido() throws Exception {
        salvarAtaque("h-filtro", "DDoS", "High", "TCP", "Blocked", "10.0.0.1", 50.0, null);

        mockMvc.perform(get("/api/ataques")
                        .param("dataInicio", "2024-05-10T00:00:00")
                        .param("dataFim", "2024-05-01T00:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/ataques")
                        .param("scoreMin", "90")
                        .param("scoreMax", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void paginaComLimiteEntre1E100() throws Exception {
        for (int i = 0; i < 3; i++) {
            salvarAtaque("h-pag-" + i, "DDoS", "High", "TCP", "Blocked", "10.0.0." + (i + 1), 10.0 + i, null);
        }

        mockMvc.perform(get("/api/ataques")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "id,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(2));

        mockMvc.perform(get("/api/ataques").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/ataques/estatisticas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].attackType").value("DDoS"))
                .andExpect(jsonPath("$[0].quantidade").value(3));
    }

    @Test
    void retorna500QuandoPrimeiraEtapaNaoRealizada() throws Exception {
        mockMvc.perform(get("/api/ataques"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.mensagem", containsString("primeira etapa")));

        mockMvc.perform(get("/api/ataques/estatisticas").header("Accept-Language", "en"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.mensagem", containsString("first stage")));
    }

    private AtaqueCibernetico salvarAtaque(
            String hash,
            String attackType,
            String severityLevel,
            String protocol,
            String actionTaken,
            String sourceIp,
            double score,
            LocalDateTime deletedAt) {
        AtaqueCibernetico a = new AtaqueCibernetico();
        a.setHash(hash);
        a.setTimestamp(LocalDateTime.of(2023, 5, 30, 6, 33, 58));
        a.setSourceIp(sourceIp);
        a.setDestinationIp("84.9.164.252");
        a.setSourcePort(31225);
        a.setDestinationPort(17616);
        a.setProtocol(protocol);
        a.setPacketLength(503);
        a.setPacketType("Data");
        a.setTrafficType("HTTP");
        a.setPayloadData("payload");
        a.setMalwareIndicators("IoC Detected");
        a.setAnomalyScores(score);
        a.setAlertsWarnings("");
        a.setAttackType(attackType);
        a.setAttackSignature("Known Pattern B");
        a.setActionTaken(actionTaken);
        a.setSeverityLevel(severityLevel);
        a.setUserInformation("Reyansh Dugal");
        a.setDeviceInformation("Mozilla/5.0");
        a.setNetworkSegment("Segment A");
        a.setGeoLocationData("Jamshedpur");
        a.setProxyInformation("150.9.97.135");
        a.setFirewallLogs("Log Data");
        a.setIdsIpsAlerts("");
        a.setLogSource("Server");
        a.setDeletedAt(deletedAt);
        return repository.save(a);
    }

    private static AtaqueRequestDto criarRequest(String sourceIp, String attackType) {
        AtaqueRequestDto dto = new AtaqueRequestDto();
        dto.setTimestamp("2023-05-30 06:33:58");
        dto.setSourceIp(sourceIp);
        dto.setDestinationIp("84.9.164.252");
        dto.setSourcePort(31225);
        dto.setDestinationPort(17616);
        dto.setProtocol("ICMP");
        dto.setPacketLength(503);
        dto.setPacketType("Data");
        dto.setTrafficType("HTTP");
        dto.setPayloadData("payload");
        dto.setMalwareIndicators("IoC Detected");
        dto.setAnomalyScores(28.67);
        dto.setAlertsWarnings("");
        dto.setAttackType(attackType);
        dto.setAttackSignature("Known Pattern B");
        dto.setActionTaken("Logged");
        dto.setSeverityLevel("Low");
        dto.setUserInformation("Reyansh Dugal");
        dto.setDeviceInformation("Mozilla/5.0");
        dto.setNetworkSegment("Segment A");
        dto.setGeoLocationData("Jamshedpur");
        dto.setProxyInformation("150.9.97.135");
        dto.setFirewallLogs("Log Data");
        dto.setIdsIpsAlerts("");
        dto.setLogSource("Server");
        return dto;
    }
}
