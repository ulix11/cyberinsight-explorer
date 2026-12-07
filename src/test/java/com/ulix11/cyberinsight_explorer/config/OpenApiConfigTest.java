package com.ulix11.cyberinsight_explorer.config;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void expoeDocumentacaoOpenApiComPathsEEsquemaBasicAuth() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.openapi").isNotEmpty())
                .andExpect(jsonPath("$.info.title").value("CyberInsight Explorer API"))
                .andExpect(jsonPath("$.info.version").value("v1"))
                .andExpect(jsonPath("$.paths['/api/ataques'].get", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/ataques'].post", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/ataques/{id}'].get", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/ataques/{id}'].put", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/ataques/{id}'].delete", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/ataques/estatisticas'].get", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/relatorios'].post", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/relatorios/{jobId}'].get", notNullValue()))
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.type").value("http"))
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"));
    }

    @Test
    void permiteAcessoPublicoAoSwaggerUi() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
