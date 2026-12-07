package com.ulix11.cyberinsight_explorer.exception;

import com.ulix11.cyberinsight_explorer.dto.ErroApiDto;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Traduz exceções de domínio, validação, banco e servidor para {@link ErroApiDto} localizado.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(ValidacaoAtaqueException.class)
    public ResponseEntity<ErroApiDto> handleValidacao(
            ValidacaoAtaqueException ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        List<String> detalhes = ex.getDetalhes().stream()
                .map(d -> msg(d.codigo(), d.args(), locale))
                .toList();
        return responder(
                HttpStatus.BAD_REQUEST,
                msg("erro.validacao.geral", null, locale),
                request,
                detalhes,
                locale);
    }

    @ExceptionHandler(FiltroInvalidoException.class)
    public ResponseEntity<ErroApiDto> handleFiltroInvalido(
            FiltroInvalidoException ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        String mensagem = msg(ex.getCodigoMensagem(), ex.getArgs(), locale);
        return responder(HttpStatus.BAD_REQUEST, mensagem, request, List.of(), locale);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroApiDto> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        String mensagem = msg("erro.filtro.parametro", new Object[] {ex.getName()}, locale);
        return responder(HttpStatus.BAD_REQUEST, mensagem, request, List.of(), locale);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErroApiDto> handleBindException(
            BindException ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        String campo = ex.getFieldErrors().isEmpty()
                ? "parametro"
                : ex.getFieldErrors().getFirst().getField();
        String mensagem = msg("erro.filtro.parametro", new Object[] {campo}, locale);
        return responder(HttpStatus.BAD_REQUEST, mensagem, request, List.of(), locale);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErroApiDto> handlePropertyReference(
            PropertyReferenceException ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        String mensagem = msg("erro.filtro.sort", new Object[] {ex.getPropertyName()}, locale);
        return responder(HttpStatus.BAD_REQUEST, mensagem, request, List.of(), locale);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ErroApiDto> handleBadRequestBodyOrParam(
            Exception ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        return responder(
                HttpStatus.BAD_REQUEST,
                msg("erro.validacao.geral", null, locale),
                request,
                List.of(),
                locale);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroApiDto> handleNaoEncontrado(
            RecursoNaoEncontradoException ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        String mensagem = msg(ex.getCodigoMensagem(), ex.getArgs(), locale);
        return responder(HttpStatus.NOT_FOUND, mensagem, request, List.of(), locale);
    }

    @ExceptionHandler({HashDuplicadoException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErroApiDto> handleConflitoHash(
            Exception ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        return responder(
                HttpStatus.CONFLICT,
                msg("erro.hash.duplicado", null, locale),
                request,
                List.of(),
                locale);
    }

    @ExceptionHandler(RelatorioNaoConcluidoException.class)
    public ResponseEntity<ErroApiDto> handleRelatorioNaoConcluido(
            RelatorioNaoConcluidoException ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        return responder(
                HttpStatus.CONFLICT,
                msg("erro.relatorio.nao.concluido", new Object[] {ex.getJobId()}, locale),
                request,
                List.of(),
                locale);
    }

    @ExceptionHandler(PrimeiraEtapaNaoRealizadaException.class)
    public ResponseEntity<ErroApiDto> handlePrimeiraEtapaNaoRealizada(
            PrimeiraEtapaNaoRealizadaException ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        log.warn("Consulta bloqueada antes da execução do Projeto 1 em {}", request.getRequestURI());
        return responder(
                HttpStatus.INTERNAL_SERVER_ERROR,
                msg("erro.primeira.etapa", null, locale),
                request,
                List.of(),
                locale);
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ErroApiDto> handleBancoIndisponivel(
            DataAccessResourceFailureException ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        log.error("Falha de conectividade com o banco em {}", request.getRequestURI(), ex);
        return responder(
                HttpStatus.SERVICE_UNAVAILABLE,
                msg("erro.banco.indisponivel", null, locale),
                request,
                List.of(),
                locale);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroApiDto> handleErroInesperado(
            Exception ex, HttpServletRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        log.error("Erro inesperado ao processar {}", request.getRequestURI(), ex);
        return responder(
                HttpStatus.INTERNAL_SERVER_ERROR,
                msg("erro.interno", null, locale),
                request,
                List.of(),
                locale);
    }

    private ResponseEntity<ErroApiDto> responder(
            HttpStatus status,
            String mensagem,
            HttpServletRequest request,
            List<String> detalhes,
            Locale locale) {
        String titulo = msg("erro.titulo." + status.value(), null, locale);
        ErroApiDto dto = new ErroApiDto(
                LocalDateTime.now(),
                status.value(),
                titulo,
                mensagem,
                request.getRequestURI(),
                detalhes);
        return ResponseEntity.status(status).body(dto);
    }

    private String msg(String codigo, Object[] args, Locale locale) {
        return messageSource.getMessage(codigo, args, codigo, locale);
    }
}
