package com.ulix11.cyberinsight_explorer.exception;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ulix11.cyberinsight_explorer.config.I18nConfig;
import com.ulix11.cyberinsight_explorer.exception.ValidacaoAtaqueException.DetalheErro;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        I18nConfig i18nConfig = new I18nConfig();
        mockMvc = MockMvcBuilders.standaloneSetup(new ProbeController())
                .setControllerAdvice(new GlobalExceptionHandler(i18nConfig.messageSource()))
                .setLocaleResolver(i18nConfig.localeResolver())
                .build();
    }

    @Test
    void trataErroValidacao400ComDetalhesLocalizadosEmPtBrEEn() throws Exception {
        mockMvc.perform(get("/probe/validacao"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Requisição inválida"))
                .andExpect(jsonPath("$.caminho").value("/probe/validacao"))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("IPv4"))));

        mockMvc.perform(get("/probe/validacao").header("Accept-Language", "en"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Bad Request"))
                .andExpect(jsonPath("$.mensagem").value("Invalid request data."))
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("Source IP"))));
    }

    @Test
    void trataRecursoNaoEncontrado404() throws Exception {
        mockMvc.perform(get("/probe/nao-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Registro de ataque 42 não encontrado."));
    }

    @Test
    void trataHashDuplicado409() throws Exception {
        mockMvc.perform(get("/probe/duplicado").param("lang", "en"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.erro").value("Conflict"))
                .andExpect(jsonPath("$.mensagem").value("An attack record with the same hash already exists."));
    }

    @Test
    void trataPrimeiraEtapaNaoRealizada500SemStackTrace() throws Exception {
        mockMvc.perform(get("/probe/primeira-etapa"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.mensagem", containsString("primeira etapa")))
                .andExpect(jsonPath("$.mensagem", not(containsString("Exception"))))
                .andExpect(jsonPath("$.detalhes").isEmpty());
    }

    @Test
    void trataErroBanco503EInesperado500SemStackTrace() throws Exception {
        mockMvc.perform(get("/probe/banco"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.mensagem", containsString("Banco de dados")))
                .andExpect(jsonPath("$.mensagem", not(containsString("segredo"))));

        mockMvc.perform(get("/probe/inesperado").header("Accept-Language", "en"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.mensagem").value("Unexpected internal error while processing the request."))
                .andExpect(jsonPath("$.mensagem", not(containsString("NullPointer"))))
                .andExpect(jsonPath("$.detalhes").isEmpty());
    }

    @RestController
    static class ProbeController {

        @GetMapping("/probe/validacao")
        void validacao() {
            throw new ValidacaoAtaqueException(List.of(new DetalheErro("erro.validacao.sourceIp")));
        }

        @GetMapping("/probe/nao-encontrado")
        void naoEncontrado() {
            throw new RecursoNaoEncontradoException("erro.nao.encontrado", 42L);
        }

        @GetMapping("/probe/duplicado")
        void duplicado() {
            throw new HashDuplicadoException();
        }

        @GetMapping("/probe/primeira-etapa")
        void primeiraEtapa() {
            throw new PrimeiraEtapaNaoRealizadaException();
        }

        @GetMapping("/probe/banco")
        void banco() {
            throw new DataAccessResourceFailureException("segredo-conexao-interna");
        }

        @GetMapping("/probe/inesperado")
        void inesperado() {
            throw new IllegalStateException("NullPointer interno detalhado");
        }
    }
}
