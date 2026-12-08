package com.ulix11.cyberinsight_explorer.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.StringJoiner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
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
                .andExpect(jsonPath("$.timestamp").value("2023-05-30 06:33:58"))
                .andExpect(jsonPath("$.sourceIp").value("103.216.15.12"))
                .andExpect(jsonPath("$.destinationIp").value("84.9.164.252"))
                .andExpect(jsonPath("$.sourcePort").value(31225))
                .andExpect(jsonPath("$.destinationPort").value(17616))
                .andExpect(jsonPath("$.protocol").value("ICMP"))
                .andExpect(jsonPath("$.packetLength").value(503))
                .andExpect(jsonPath("$.packetType").value("Data"))
                .andExpect(jsonPath("$.trafficType").value("HTTP"))
                .andExpect(jsonPath("$.payloadData").value("payload"))
                .andExpect(jsonPath("$.malwareIndicators").value("IoC Detected"))
                .andExpect(jsonPath("$.anomalyScores").value(28.67))
                .andExpect(jsonPath("$.alertsWarnings").value(""))
                .andExpect(jsonPath("$.attackType").value("Malware"))
                .andExpect(jsonPath("$.attackSignature").value("Known Pattern B"))
                .andExpect(jsonPath("$.actionTaken").value("Logged"))
                .andExpect(jsonPath("$.severityLevel").value("Medium"))
                .andExpect(jsonPath("$.userInformation").value("Reyansh Dugal"))
                .andExpect(jsonPath("$.deviceInformation").value("Mozilla/5.0"))
                .andExpect(jsonPath("$.networkSegment").value("Segment A"))
                .andExpect(jsonPath("$.geoLocationData").value("Jamshedpur"))
                .andExpect(jsonPath("$.proxyInformation").value("150.9.97.135"))
                .andExpect(jsonPath("$.firewallLogs").value("Log Data"))
                .andExpect(jsonPath("$.idsIpsAlerts").value(""))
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
        String hashEsperado = sha256UnitSeparator(request);

        mockMvc.perform(post("/api/ataques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/ataques/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.hash").value(hashEsperado))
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
    void ocultaRegistrosExcluidosEmTodosOsFluxos() throws Exception {
        AtaqueCibernetico ativo =
                salvarAtaque("h-visivel", "DDoS", "High", "TCP", "Blocked", "10.0.0.1", 80.0, null);
        AtaqueCibernetico excluido =
                salvarAtaque("h-oculto", "DDoS", "High", "TCP", "Blocked", "10.0.0.2", 90.0, LocalDateTime.now());

        mockMvc.perform(get("/api/ataques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(ativo.getId()));

        mockMvc.perform(get("/api/ataques/{id}", excluido.getId()))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/ataques/estatisticas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].quantidade").value(1))
                .andExpect(jsonPath("$[0].mediaAnomalyScores").value(80.0));

        MvcResult agendamento = mockMvc.perform(post("/api/relatorios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isAccepted())
                .andReturn();
        String jobId = objectMapper.readTree(agendamento.getResponse().getContentAsString())
                .get("jobId").asText();

        long limite = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < limite) {
            MvcResult consulta = mockMvc.perform(get("/api/relatorios/{jobId}", jobId))
                    .andExpect(status().isOk())
                    .andReturn();
            JsonNode json = objectMapper.readTree(consulta.getResponse().getContentAsString());
            if ("CONCLUIDO".equals(json.get("status").asText())) {
                assertThat(json.get("totalRegistros").asLong()).isEqualTo(1L);
                assertThat(json.get("registros").size()).isEqualTo(1);
                assertThat(json.get("registros").get(0).get("hash").asText()).isEqualTo("h-visivel");
                return;
            }
            Thread.sleep(25);
        }
        throw new AssertionError("Relatório não concluiu a tempo");
    }

    @Test
    void combinaTodosOsDezFiltrosViaHttp() throws Exception {
        AtaqueCibernetico alvo = salvarAtaqueComData(
                "h-10f-alvo", "DDoS", "Critical", "TCP", "Blocked", "192.168.10.1", "172.16.0.5",
                LocalDateTime.of(2024, 6, 15, 12, 0, 0), 75.5, null);
        salvarAtaqueComData(
                "h-10f-excluido", "DDoS", "Critical", "TCP", "Blocked", "192.168.10.1", "172.16.0.5",
                LocalDateTime.of(2024, 6, 15, 12, 0, 0), 75.5, LocalDateTime.now());
        salvarAtaqueComData(
                "h-10f-fora-score", "DDoS", "Critical", "TCP", "Blocked", "192.168.10.1", "172.16.0.5",
                LocalDateTime.of(2024, 6, 15, 12, 0, 0), 99.0, null);
        salvarAtaqueComData(
                "h-10f-outro-tipo", "Malware", "Critical", "TCP", "Blocked", "192.168.10.1", "172.16.0.5",
                LocalDateTime.of(2024, 6, 15, 12, 0, 0), 75.5, null);

        mockMvc.perform(get("/api/ataques")
                        .param("attackType", "DDoS")
                        .param("severityLevel", "Critical")
                        .param("protocol", "TCP")
                        .param("actionTaken", "Blocked")
                        .param("sourceIp", "192.168.10.1")
                        .param("destinationIp", "172.16.0.5")
                        .param("dataInicio", "2024-06-15T00:00:00")
                        .param("dataFim", "2024-06-15T23:59:59")
                        .param("scoreMin", "70.0")
                        .param("scoreMax", "80.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(alvo.getId()))
                .andExpect(jsonPath("$.content[0].hash").value("h-10f-alvo"));
    }

    @Test
    void retorna400QuandoPayloadInvalido() throws Exception {
        AtaqueCibernetico existente =
                salvarAtaque("h-existente-put", "Malware", "Low", "ICMP", "Logged", "10.0.0.10", 10.0, null);

        AtaqueRequestDto invalido = criarRequest("999.0.0.1", "DDoS");
        invalido.setTimestamp("30/05/2023");
        invalido.setDestinationIp("10.0.1");
        invalido.setSourcePort(70000);
        invalido.setDestinationPort(-1);
        invalido.setPacketLength(-10);
        invalido.setAnomalyScores(-0.5);

        String payloadJson = objectMapper.writeValueAsString(invalido);

        mockMvc.perform(post("/api/ataques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos na requisição."))
                .andExpect(jsonPath("$.detalhes", hasSize(7)))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("Timestamp"))))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("IP de origem"))))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("IP de destino"))))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("Porta de origem"))))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("Porta de destino"))))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("Tamanho do pacote"))))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("Anomaly score"))));

        mockMvc.perform(put("/api/ataques/{id}", existente.getId())
                        .header("Accept-Language", "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Invalid request data."))
                .andExpect(jsonPath("$.detalhes", hasSize(7)))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("Source IP"))));
    }

    @Test
    void retorna400ParaIntervaloDeFiltroInvalido() throws Exception {
        salvarAtaque("h-filtro", "DDoS", "High", "TCP", "Blocked", "10.0.0.1", 50.0, null);

        mockMvc.perform(get("/api/ataques")
                        .param("dataInicio", "2024-05-10T00:00:00")
                        .param("dataFim", "2024-05-01T00:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem", containsString("dataInicio")));

        mockMvc.perform(get("/api/ataques")
                        .param("lang", "en")
                        .param("scoreMin", "90")
                        .param("scoreMax", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem", containsString("scoreMin cannot be greater than scoreMax")));

        mockMvc.perform(get("/api/ataques").param("scoreMin", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem", containsString("scoreMin")));

        mockMvc.perform(get("/api/ataques").param("dataInicio", "not-a-date").param("lang", "en"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem", containsString("Invalid query parameter: dataInicio")));

        mockMvc.perform(get("/api/ataques").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem", containsString("page")));

        mockMvc.perform(get("/api/ataques").param("sort", "campoInexistente,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem", containsString("campoInexistente")));
    }

    @Test
    void paginaComLimiteEntre1E100() throws Exception {
        AtaqueCibernetico a1 = salvarAtaque("h-pag-0", "DDoS", "High", "TCP", "Blocked", "10.0.0.1", 10.0, null);
        AtaqueCibernetico a2 = salvarAtaque("h-pag-1", "DDoS", "High", "TCP", "Blocked", "10.0.0.2", 11.0, null);
        AtaqueCibernetico a3 = salvarAtaque("h-pag-2", "DDoS", "High", "TCP", "Blocked", "10.0.0.3", 12.0, null);

        mockMvc.perform(get("/api/ataques")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "id,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id").value(a3.getId()))
                .andExpect(jsonPath("$.content[1].id").value(a2.getId()))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(2));

        mockMvc.perform(get("/api/ataques").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(a1.getId()));

        mockMvc.perform(get("/api/ataques").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));

        mockMvc.perform(get("/api/ataques").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/ataques").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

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

    private AtaqueCibernetico salvarAtaqueComData(
            String hash,
            String attackType,
            String severityLevel,
            String protocol,
            String actionTaken,
            String sourceIp,
            String destinationIp,
            LocalDateTime timestamp,
            double score,
            LocalDateTime deletedAt) {
        AtaqueCibernetico a = new AtaqueCibernetico();
        a.setHash(hash);
        a.setTimestamp(timestamp);
        a.setSourceIp(sourceIp);
        a.setDestinationIp(destinationIp);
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

    private static String sha256UnitSeparator(AtaqueRequestDto dto) throws Exception {
        StringJoiner joiner = new StringJoiner("\u001f");
        joiner.add(dto.getTimestamp());
        joiner.add(dto.getSourceIp());
        joiner.add(dto.getDestinationIp());
        joiner.add(String.valueOf(dto.getSourcePort()));
        joiner.add(String.valueOf(dto.getDestinationPort()));
        joiner.add(dto.getProtocol());
        joiner.add(String.valueOf(dto.getPacketLength()));
        joiner.add(dto.getPacketType());
        joiner.add(dto.getTrafficType());
        joiner.add(dto.getPayloadData());
        joiner.add(dto.getMalwareIndicators());
        joiner.add(String.valueOf(dto.getAnomalyScores()));
        joiner.add(dto.getAlertsWarnings());
        joiner.add(dto.getAttackType());
        joiner.add(dto.getAttackSignature());
        joiner.add(dto.getActionTaken());
        joiner.add(dto.getSeverityLevel());
        joiner.add(dto.getUserInformation());
        joiner.add(dto.getDeviceInformation());
        joiner.add(dto.getNetworkSegment());
        joiner.add(dto.getGeoLocationData());
        joiner.add(dto.getProxyInformation());
        joiner.add(dto.getFirewallLogs());
        joiner.add(dto.getIdsIpsAlerts());
        joiner.add(dto.getLogSource());
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(joiner.toString().getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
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
