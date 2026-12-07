package com.ulix11.cyberinsight_explorer.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class WebPageTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void entregaIndexHtmlNaRaizSemAutenticacao() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("CyberInsight Explorer")))
                .andExpect(content().string(containsString("id=\"login-form\"")))
                .andExpect(content().string(containsString("id=\"lang-select\"")));
    }

    @Test
    void entregaPaginaWebComControlesDeFiltrosPaginacaoEstatisticasCrudERelatorios() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("id=\"filter-form\"")))
                .andExpect(content().string(containsString("name=\"attackType\"")))
                .andExpect(content().string(containsString("name=\"severityLevel\"")))
                .andExpect(content().string(containsString("name=\"protocol\"")))
                .andExpect(content().string(containsString("name=\"actionTaken\"")))
                .andExpect(content().string(containsString("name=\"sourceIp\"")))
                .andExpect(content().string(containsString("name=\"destinationIp\"")))
                .andExpect(content().string(containsString("name=\"dataInicio\"")))
                .andExpect(content().string(containsString("name=\"dataFim\"")))
                .andExpect(content().string(containsString("name=\"scoreMin\"")))
                .andExpect(content().string(containsString("name=\"scoreMax\"")))
                .andExpect(content().string(containsString("id=\"btn-prev-page\"")))
                .andExpect(content().string(containsString("id=\"btn-next-page\"")))
                .andExpect(content().string(containsString("id=\"stats-container\"")))
                .andExpect(content().string(containsString("id=\"attack-form\"")))
                .andExpect(content().string(containsString("id=\"btn-generate-report\"")))
                .andExpect(content().string(containsString("id=\"btn-download-csv\"")))
                .andExpect(content().string(containsString("/api/ataques")))
                .andExpect(content().string(containsString("/api/ataques/estatisticas")))
                .andExpect(content().string(containsString("/api/relatorios")));
    }
}
