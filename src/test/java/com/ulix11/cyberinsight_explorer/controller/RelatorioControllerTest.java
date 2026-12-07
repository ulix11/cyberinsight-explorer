package com.ulix11.cyberinsight_explorer.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import com.ulix11.cyberinsight_explorer.repository.AtaqueCiberneticoRepository;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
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
@AutoConfigureMockMvc
class RelatorioControllerTest {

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
    void geraEConsultaRelatorioAssincrono() throws Exception {
        repository.save(criarAtaque("h-c-1", "DDoS", 85.0, null));
        repository.save(criarAtaque("h-c-2", "DDoS", 40.0, LocalDateTime.now()));
        repository.save(criarAtaque("h-c-3", "Malware", 25.0, null));

        MvcResult agendamento = mockMvc.perform(post("/api/relatorios")
                        .header("Authorization", basicUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"attackType": "DDoS"}
                                """))
                .andExpect(status().isAccepted())
                .andExpect(header().string("Location", containsString("/api/relatorios/")))
                .andExpect(jsonPath("$.jobId").isNotEmpty())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andReturn();

        String jobId = objectMapper.readTree(agendamento.getResponse().getContentAsString())
                .get("jobId")
                .asText();

        aguardarConcluido(jobId);

        mockMvc.perform(get("/api/relatorios/{jobId}", jobId)
                        .header("Authorization", basicUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDO"))
                .andExpect(jsonPath("$.totalRegistros").value(1))
                .andExpect(jsonPath("$.registros", hasSize(1)))
                .andExpect(jsonPath("$.registros[0].hash").value("h-c-1"))
                .andExpect(jsonPath("$.estatisticas[0].attackType").value("DDoS"));
    }

    @Test
    void retorna500QuandoPrimeiraEtapaNaoRealizada() throws Exception {
        mockMvc.perform(post("/api/relatorios")
                        .header("Authorization", basicUser()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.mensagem", containsString("primeira etapa")));
    }

    @Test
    void retorna404ParaJobDesconhecido() throws Exception {
        mockMvc.perform(get("/api/relatorios/{jobId}", "job-inexistente")
                        .header("Authorization", basicUser()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void baixaCsvQuandoRelatorioConcluido() throws Exception {
        repository.save(criarAtaque("h-csv-ctrl", "Intrusion", 72.5, null));

        MvcResult agendamento = mockMvc.perform(post("/api/relatorios")
                        .header("Authorization", basicUser()))
                .andExpect(status().isAccepted())
                .andReturn();

        String jobId = objectMapper.readTree(agendamento.getResponse().getContentAsString())
                .get("jobId")
                .asText();

        aguardarConcluido(jobId);

        mockMvc.perform(get("/api/relatorios/{jobId}/csv", jobId)
                        .header("Authorization", basicUser()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(header().string("Content-Disposition", containsString("relatorio-" + jobId + ".csv")))
                .andExpect(content().string(containsString("h-csv-ctrl")))
                .andExpect(content().string(containsString("Intrusion")));
    }

    @Test
    void retorna400QuandoFiltroDeRelatorioTemIntervaloInvalido() throws Exception {
        repository.save(criarAtaque("h-val", "DDoS", 50.0, null));

        mockMvc.perform(post("/api/relatorios")
                        .header("Authorization", basicUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scoreMin": 80.0, "scoreMax": 20.0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private void aguardarConcluido(String jobId) throws Exception {
        long limite = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < limite) {
            MvcResult res = mockMvc.perform(get("/api/relatorios/{jobId}", jobId)
                            .header("Authorization", basicUser()))
                    .andExpect(status().isOk())
                    .andReturn();
            JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
            String status = json.get("status").asText();
            if ("CONCLUIDO".equals(status) || "ERRO".equals(status)) {
                return;
            }
            Thread.sleep(25);
        }
        throw new AssertionError("Relatório não concluiu a tempo");
    }

    private static String basicUser() {
        return "Basic " + Base64.getEncoder()
                .encodeToString("user:user123".getBytes(StandardCharsets.UTF_8));
    }

    private static AtaqueCibernetico criarAtaque(
            String hash, String attackType, double score, LocalDateTime deletedAt) {
        AtaqueCibernetico a = new AtaqueCibernetico();
        a.setHash(hash);
        a.setTimestamp(LocalDateTime.of(2023, 5, 30, 6, 33, 58));
        a.setSourceIp("103.216.15.12");
        a.setDestinationIp("84.9.164.252");
        a.setSourcePort(31225);
        a.setDestinationPort(17616);
        a.setProtocol("ICMP");
        a.setPacketLength(503);
        a.setPacketType("Data");
        a.setTrafficType("HTTP");
        a.setPayloadData("payload");
        a.setMalwareIndicators("");
        a.setAnomalyScores(score);
        a.setAlertsWarnings("");
        a.setAttackType(attackType);
        a.setAttackSignature("Known Pattern B");
        a.setActionTaken("Logged");
        a.setSeverityLevel("Low");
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
