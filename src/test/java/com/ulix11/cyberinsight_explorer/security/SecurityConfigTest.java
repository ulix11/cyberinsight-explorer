package com.ulix11.cyberinsight_explorer.security;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import com.ulix11.cyberinsight_explorer.repository.AtaqueCiberneticoRepository;
import java.nio.charset.StandardCharsets;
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
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AtaqueCiberneticoRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    private Long idAtivo;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        AtaqueCibernetico a = new AtaqueCibernetico();
        a.setHash("hash-sec-1");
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
        a.setAnomalyScores(28.67);
        a.setAlertsWarnings("");
        a.setAttackType("Malware");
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
        idAtivo = repository.save(a).getId();
    }

    @Test
    void rejeitaRequisicaoSemAutenticacaoCom401() throws Exception {
        mockMvc.perform(get("/api/ataques"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.caminho").value("/api/ataques"))
                .andExpect(jsonPath("$.mensagem", containsString("Autenticação")));

        mockMvc.perform(post("/api/relatorios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void aplicaAutorizacaoPorPapelUserEAdmin() throws Exception {
        String payload = payloadJson("10.0.0.50");

        mockMvc.perform(post("/api/ataques")
                        .header("Authorization", basic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.mensagem", containsString("ADMIN")));

        mockMvc.perform(put("/api/ataques/{id}", idAtivo)
                        .header("Authorization", basic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(delete("/api/ataques/{id}", idAtivo)
                        .header("Authorization", basic("user", "user123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/ataques")
                        .header("Authorization", basic("user", "user123")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/ataques/estatisticas")
                        .header("Authorization", basic("user", "user123")))
                .andExpect(status().isOk());

        MvcResult agendamento = mockMvc.perform(post("/api/relatorios")
                        .header("Authorization", basic("user", "user123")))
                .andExpect(status().isAccepted())
                .andReturn();

        String jobId = objectMapper.readTree(agendamento.getResponse().getContentAsString())
                .get("jobId")
                .asText();

        mockMvc.perform(get("/api/relatorios/{jobId}", jobId)
                        .header("Authorization", basic("user", "user123")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/ataques")
                        .header("Authorization", basic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/ataques/{id}", idAtivo)
                        .header("Authorization", basic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadJson("10.0.0.51")))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/ataques/{id}", idAtivo)
                        .header("Authorization", basic("admin", "admin123")))
                .andExpect(status().isNoContent());
    }

    @Test
    void adminCriaAtaqueComHashSha256Compativel() throws Exception {
        mockMvc.perform(post("/api/ataques")
                        .header("Authorization", basic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadJson("10.0.0.50")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/ataques/")))
                .andExpect(jsonPath("$.hash").value("0d920cdbda227ba959a6dcc7e9065d868c32a5d56b5b0e0b3207142b733513b8"));
    }

    @Test
    void permiteUserLerAtaquesEAcionarRelatorios() throws Exception {
        mockMvc.perform(get("/api/ataques")
                        .header("Authorization", basic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/relatorios/qualquer-id")
                        .header("Authorization", basic("user", "user123")))
                .andExpect(status().is(not(401)))
                .andExpect(status().is(not(403)));
    }

    @Test
    void localizaMensagens401E403EmPtBrEEn() throws Exception {
        mockMvc.perform(get("/api/ataques").param("lang", "en"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Unauthorized"))
                .andExpect(jsonPath("$.mensagem", containsString("Authentication required")));

        mockMvc.perform(delete("/api/ataques/{id}", idAtivo)
                        .header("Authorization", basic("user", "user123"))
                        .header("Accept-Language", "en"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("Forbidden"))
                .andExpect(jsonPath("$.mensagem", containsString("ADMIN role")));
    }

    @Test
    void permiteAcessoPublicoAPaginaWebEOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/index.html"))
                .andExpect(status().is(not(401)))
                .andExpect(status().is(not(403)));
    }

    @Test
    void rejeitaCredenciaisInvalidasCom401() throws Exception {
        mockMvc.perform(get("/api/ataques")
                        .header("Authorization", basic("user", "senha-errada")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    private static String basic(String usuario, String senha) {
        String token = Base64.getEncoder()
                .encodeToString((usuario + ":" + senha).getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }

    private static String payloadJson(String sourceIp) {
        return """
                {
                  "timestamp": "2023-05-30 06:33:58",
                  "sourceIp": "%s",
                  "destinationIp": "84.9.164.252",
                  "sourcePort": 31225,
                  "destinationPort": 17616,
                  "protocol": "ICMP",
                  "packetLength": 503,
                  "packetType": "Data",
                  "trafficType": "HTTP",
                  "payloadData": "payload",
                  "malwareIndicators": "IoC Detected",
                  "anomalyScores": 28.67,
                  "alertsWarnings": "",
                  "attackType": "Malware",
                  "attackSignature": "Known Pattern B",
                  "actionTaken": "Logged",
                  "severityLevel": "Low",
                  "userInformation": "Reyansh Dugal",
                  "deviceInformation": "Mozilla/5.0",
                  "networkSegment": "Segment A",
                  "geoLocationData": "Jamshedpur",
                  "proxyInformation": "150.9.97.135",
                  "firewallLogs": "Log Data",
                  "idsIpsAlerts": "",
                  "logSource": "Server"
                }
                """.formatted(sourceIp);
    }
}
