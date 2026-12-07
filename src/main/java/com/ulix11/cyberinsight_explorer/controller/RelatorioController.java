package com.ulix11.cyberinsight_explorer.controller;

import com.ulix11.cyberinsight_explorer.dto.AtaqueFiltroDto;
import com.ulix11.cyberinsight_explorer.dto.RelatorioJobDto;
import com.ulix11.cyberinsight_explorer.dto.RelatorioStatusDto;
import com.ulix11.cyberinsight_explorer.service.RelatorioService;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Endpoints REST para solicitação assíncrona, consulta de status e exportação CSV de relatórios.
 */
@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @PostMapping
    public ResponseEntity<RelatorioStatusDto> iniciar(
            @RequestBody(required = false) AtaqueFiltroDto filtro) {
        RelatorioStatusDto iniciado =
                relatorioService.iniciarRelatorio(filtro, LocaleContextHolder.getLocale());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{jobId}")
                .buildAndExpand(iniciado.jobId())
                .toUri();
        return ResponseEntity.accepted().location(location).body(iniciado);
    }

    @GetMapping("/{jobId}")
    public RelatorioJobDto consultar(@PathVariable String jobId) {
        return relatorioService.consultarRelatorio(jobId);
    }

    @GetMapping("/{jobId}/csv")
    public ResponseEntity<byte[]> exportarCsv(@PathVariable String jobId) {
        String csv = relatorioService.exportarCsv(jobId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-" + jobId + ".csv")
                .build());
        return ResponseEntity.ok()
                .headers(headers)
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
