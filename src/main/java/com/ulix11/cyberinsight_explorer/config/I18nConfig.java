package com.ulix11.cyberinsight_explorer.config;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

/**
 * Configuração de internacionalização ({@code pt-BR} padrão e {@code en}) via {@code ?lang=}
 * ou cabeçalho {@code Accept-Language}.
 */
@Configuration
public class I18nConfig {

    private static final Locale LOCALE_PT_BR = Locale.forLanguageTag("pt-BR");
    private static final List<Locale> LOCALES_SUPORTADOS =
            List.of(LOCALE_PT_BR, Locale.ENGLISH);

    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasename("messages");
        source.setDefaultEncoding(StandardCharsets.UTF_8.name());
        source.setFallbackToSystemLocale(false);
        source.setDefaultLocale(LOCALE_PT_BR);
        return source;
    }

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver() {
            @Override
            public Locale resolveLocale(HttpServletRequest request) {
                String langParam = request.getParameter("lang");
                if (langParam != null && !langParam.isBlank()) {
                    Locale solicitado = Locale.forLanguageTag(langParam.trim());
                    if ("en".equalsIgnoreCase(solicitado.getLanguage())) {
                        return Locale.ENGLISH;
                    }
                    if ("pt".equalsIgnoreCase(solicitado.getLanguage())) {
                        return LOCALE_PT_BR;
                    }
                }
                return super.resolveLocale(request);
            }
        };
        resolver.setSupportedLocales(LOCALES_SUPORTADOS);
        resolver.setDefaultLocale(LOCALE_PT_BR);
        return resolver;
    }
}
