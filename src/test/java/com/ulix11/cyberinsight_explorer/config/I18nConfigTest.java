package com.ulix11.cyberinsight_explorer.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.LocaleResolver;

class I18nConfigTest {

    private final I18nConfig config = new I18nConfig();
    private final MessageSource messageSource = config.messageSource();
    private final LocaleResolver localeResolver = config.localeResolver();

    @Test
    void resolveMensagensEmPtBrEEn() {
        Locale ptBr = Locale.forLanguageTag("pt-BR");
        Locale en = Locale.ENGLISH;

        String msgPt = messageSource.getMessage("erro.primeira.etapa", null, ptBr);
        String msgEn = messageSource.getMessage("erro.primeira.etapa", null, en);

        assertThat(msgPt).contains("primeira etapa").contains("Projeto 1");
        assertThat(msgEn).contains("first stage").contains("Project 1");
        assertThat(msgPt).isNotEqualTo(msgEn);
    }

    @Test
    void resolveLocalePorQueryParamLangOuAcceptLanguage() {
        MockHttpServletRequest padrao = new MockHttpServletRequest();
        assertThat(localeResolver.resolveLocale(padrao)).isEqualTo(Locale.forLanguageTag("pt-BR"));

        MockHttpServletRequest viaHeader = new MockHttpServletRequest();
        viaHeader.addHeader("Accept-Language", "en-US,en;q=0.9");
        assertThat(localeResolver.resolveLocale(viaHeader).getLanguage()).isEqualTo("en");

        MockHttpServletRequest viaParam = new MockHttpServletRequest();
        viaParam.addHeader("Accept-Language", "pt-BR");
        viaParam.setParameter("lang", "en");
        assertThat(localeResolver.resolveLocale(viaParam).getLanguage()).isEqualTo("en");

        MockHttpServletRequest viaParamPt = new MockHttpServletRequest();
        viaParamPt.addHeader("Accept-Language", "en");
        viaParamPt.setParameter("lang", "pt-BR");
        assertThat(localeResolver.resolveLocale(viaParamPt)).isEqualTo(Locale.forLanguageTag("pt-BR"));
    }

    @Test
    void bundlesContemChavesObrigatoriasEmPtBrEEn() {
        List<String> chaves = List.of(
                "erro.titulo.400",
                "erro.titulo.401",
                "erro.titulo.403",
                "erro.titulo.404",
                "erro.titulo.409",
                "erro.titulo.500",
                "erro.titulo.503",
                "erro.primeira.etapa",
                "erro.nao.encontrado",
                "erro.relatorio.nao.encontrado",
                "erro.relatorio.nao.concluido",
                "erro.hash.duplicado",
                "erro.validacao.geral",
                "erro.validacao.timestamp",
                "erro.autenticacao",
                "erro.autorizacao",
                "erro.banco.indisponivel",
                "erro.interno",
                "erro.relatorio.falha");

        Locale ptBr = Locale.forLanguageTag("pt-BR");
        Locale en = Locale.ENGLISH;

        for (String chave : chaves) {
            String pt = messageSource.getMessage(chave, new Object[] {"1"}, ptBr);
            String ing = messageSource.getMessage(chave, new Object[] {"1"}, en);
            assertThat(pt).isNotBlank().isNotEqualTo(chave);
            assertThat(ing).isNotBlank().isNotEqualTo(chave);
        }
    }
}
