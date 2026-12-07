package com.ulix11.cyberinsight_explorer.service;

import com.ulix11.cyberinsight_explorer.dto.AtaqueFiltroDto;
import com.ulix11.cyberinsight_explorer.dto.AtaqueResponseDto;
import com.ulix11.cyberinsight_explorer.dto.EstatisticaAtaqueDto;
import com.ulix11.cyberinsight_explorer.dto.RelatorioJobDto;
import com.ulix11.cyberinsight_explorer.dto.RelatorioStatus;
import com.ulix11.cyberinsight_explorer.dto.RelatorioStatusDto;
import com.ulix11.cyberinsight_explorer.exception.RecursoNaoEncontradoException;
import com.ulix11.cyberinsight_explorer.exception.RelatorioNaoConcluidoException;
import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import com.ulix11.cyberinsight_explorer.repository.AtaqueCiberneticoRepository;
import com.ulix11.cyberinsight_explorer.repository.AtaqueSpecification;
import jakarta.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/**
 * Gera relatórios filtrados e estatísticas de forma assíncrona via {@link CompletableFuture}
 * sobre pool de threads dedicado, mantendo o estado dos jobs em memória.
 */
@Service
public class RelatorioService {

    private static final Logger log = LoggerFactory.getLogger(RelatorioService.class);
    private static final DateTimeFormatter FORMATTER_TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AtaqueCiberneticoRepository repository;
    private final AtaqueService ataqueService;
    private final MessageSource messageSource;
    private final Executor executor;
    private final ExecutorService executorProprio;
    private final Map<String, RelatorioJobDto> jobs = new ConcurrentHashMap<>();

    @Autowired
    public RelatorioService(
            AtaqueCiberneticoRepository repository,
            AtaqueService ataqueService,
            MessageSource messageSource) {
        AtomicInteger contador = new AtomicInteger(1);
        ExecutorService pool = Executors.newFixedThreadPool(2, runnable -> {
            Thread t = new Thread(runnable, "relatorio-async-" + contador.getAndIncrement());
            t.setDaemon(true);
            return t;
        });
        this.repository = repository;
        this.ataqueService = ataqueService;
        this.messageSource = messageSource;
        this.executor = pool;
        this.executorProprio = pool;
    }

    RelatorioService(
            AtaqueCiberneticoRepository repository,
            AtaqueService ataqueService,
            MessageSource messageSource,
            Executor executorCustomizado) {
        this.repository = repository;
        this.ataqueService = ataqueService;
        this.messageSource = messageSource;
        this.executor = executorCustomizado;
        this.executorProprio = null;
    }

    @PreDestroy
    public void encerrarPool() {
        if (executorProprio != null) {
            executorProprio.shutdown();
        }
    }

    public RelatorioStatusDto iniciarRelatorio(AtaqueFiltroDto filtro, Locale locale) {
        ataqueService.validarFiltros(filtro);
        ataqueService.verificarPrimeiraEtapa();

        String jobId = UUID.randomUUID().toString();
        LocalDateTime criadoEm = LocalDateTime.now();
        jobs.put(jobId, new RelatorioJobDto(
                jobId,
                RelatorioStatus.PENDENTE,
                criadoEm,
                null,
                0L,
                List.of(),
                List.of(),
                null));

        CompletableFuture.runAsync(() -> processarRelatorio(jobId, filtro, criadoEm, locale), executor);
        return new RelatorioStatusDto(jobId, RelatorioStatus.PENDENTE, criadoEm);
    }

    public RelatorioJobDto consultarRelatorio(String jobId) {
        RelatorioJobDto job = jobs.get(jobId);
        if (job == null) {
            throw new RecursoNaoEncontradoException("erro.relatorio.nao.encontrado", jobId);
        }
        return job;
    }

    public String exportarCsv(String jobId) {
        RelatorioJobDto job = consultarRelatorio(jobId);
        if (job.status() != RelatorioStatus.CONCLUIDO) {
            throw new RelatorioNaoConcluidoException(jobId);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("id,hash,timestamp,sourceIp,destinationIp,sourcePort,destinationPort,protocol,")
                .append("packetLength,packetType,trafficType,payloadData,malwareIndicators,")
                .append("anomalyScores,alertsWarnings,attackType,attackSignature,actionTaken,")
                .append("severityLevel,userInformation,deviceInformation,networkSegment,")
                .append("geoLocationData,proxyInformation,firewallLogs,idsIpsAlerts,logSource\n");

        for (AtaqueResponseDto r : job.registros()) {
            sb.append(csv(r.id())).append(',')
                    .append(csv(r.hash())).append(',')
                    .append(csv(r.timestamp() != null ? FORMATTER_TS.format(r.timestamp()) : "")).append(',')
                    .append(csv(r.sourceIp())).append(',')
                    .append(csv(r.destinationIp())).append(',')
                    .append(csv(r.sourcePort())).append(',')
                    .append(csv(r.destinationPort())).append(',')
                    .append(csv(r.protocol())).append(',')
                    .append(csv(r.packetLength())).append(',')
                    .append(csv(r.packetType())).append(',')
                    .append(csv(r.trafficType())).append(',')
                    .append(csv(r.payloadData())).append(',')
                    .append(csv(r.malwareIndicators())).append(',')
                    .append(csv(r.anomalyScores())).append(',')
                    .append(csv(r.alertsWarnings())).append(',')
                    .append(csv(r.attackType())).append(',')
                    .append(csv(r.attackSignature())).append(',')
                    .append(csv(r.actionTaken())).append(',')
                    .append(csv(r.severityLevel())).append(',')
                    .append(csv(r.userInformation())).append(',')
                    .append(csv(r.deviceInformation())).append(',')
                    .append(csv(r.networkSegment())).append(',')
                    .append(csv(r.geoLocationData())).append(',')
                    .append(csv(r.proxyInformation())).append(',')
                    .append(csv(r.firewallLogs())).append(',')
                    .append(csv(r.idsIpsAlerts())).append(',')
                    .append(csv(r.logSource())).append('\n');
        }
        return sb.toString();
    }

    private void processarRelatorio(
            String jobId, AtaqueFiltroDto filtro, LocalDateTime criadoEm, Locale locale) {
        jobs.put(jobId, new RelatorioJobDto(
                jobId,
                RelatorioStatus.PROCESSANDO,
                criadoEm,
                null,
                0L,
                List.of(),
                List.of(),
                null));

        try {
            List<AtaqueCibernetico> encontrados = repository.findAll(
                    AtaqueSpecification.comFiltros(filtro),
                    Sort.by(Sort.Direction.ASC, "id"));

            List<AtaqueResponseDto> registros = encontrados.stream()
                    .map(AtaqueResponseDto::from)
                    .toList();

            List<EstatisticaAtaqueDto> estatisticas = calcularEstatisticas(encontrados);

            jobs.put(jobId, new RelatorioJobDto(
                    jobId,
                    RelatorioStatus.CONCLUIDO,
                    criadoEm,
                    LocalDateTime.now(),
                    registros.size(),
                    estatisticas,
                    registros,
                    null));
        } catch (Exception ex) {
            log.error("Erro ao gerar relatório assíncrono {}", jobId, ex);
            String mensagem = messageSource.getMessage(
                    "erro.relatorio.falha", null, "Falha ao processar relatório assíncrono.", locale);
            jobs.put(jobId, new RelatorioJobDto(
                    jobId,
                    RelatorioStatus.ERRO,
                    criadoEm,
                    LocalDateTime.now(),
                    0L,
                    List.of(),
                    List.of(),
                    mensagem));
        }
    }

    private static List<EstatisticaAtaqueDto> calcularEstatisticas(List<AtaqueCibernetico> ataques) {
        Map<String, List<AtaqueCibernetico>> porTipo = ataques.stream()
                .collect(Collectors.groupingBy(a -> a.getAttackType() == null ? "" : a.getAttackType()));

        return porTipo.entrySet().stream()
                .map(entry -> {
                    double media = entry.getValue().stream()
                            .map(AtaqueCibernetico::getAnomalyScores)
                            .filter(s -> s != null)
                            .mapToDouble(Double::doubleValue)
                            .average()
                            .orElse(0.0);
                    return new EstatisticaAtaqueDto(entry.getKey(), entry.getValue().size(), media);
                })
                .sorted(Comparator.comparingLong(EstatisticaAtaqueDto::quantidade).reversed()
                        .thenComparing(EstatisticaAtaqueDto::attackType))
                .toList();
    }

    private static String csv(Object valor) {
        if (valor == null) {
            return "";
        }
        String texto = valor.toString();
        if (texto.contains(",") || texto.contains("\"") || texto.contains("\n") || texto.contains("\r")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
