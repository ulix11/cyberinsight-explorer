package com.ulix11.cyberinsight_explorer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ulix11.cyberinsight_explorer.dto.AtaqueFiltroDto;
import com.ulix11.cyberinsight_explorer.dto.RelatorioJobDto;
import com.ulix11.cyberinsight_explorer.dto.RelatorioStatus;
import com.ulix11.cyberinsight_explorer.dto.RelatorioStatusDto;
import com.ulix11.cyberinsight_explorer.exception.PrimeiraEtapaNaoRealizadaException;
import com.ulix11.cyberinsight_explorer.exception.RecursoNaoEncontradoException;
import com.ulix11.cyberinsight_explorer.exception.RelatorioNaoConcluidoException;
import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import com.ulix11.cyberinsight_explorer.repository.AtaqueCiberneticoRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@SpringBootTest
class RelatorioServiceTest {

    @Autowired
    private RelatorioService relatorioService;

    @Autowired
    private AtaqueCiberneticoRepository repository;

    @Autowired
    private AtaqueService ataqueService;

    @Autowired
    private MessageSource messageSource;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void retornaEstadoInicialPendenteEConcluiSemIncluirExcluidosLogicamente() throws Exception {
        repository.save(criarAtaque("h-rel-1", "DDoS", 80.0, null));
        repository.save(criarAtaque("h-rel-2", "DDoS", 40.0, LocalDateTime.now()));
        repository.save(criarAtaque("h-rel-3", "Malware", 20.0, null));

        AtaqueFiltroDto filtro = new AtaqueFiltroDto();
        filtro.setAttackType("DDoS");

        RelatorioStatusDto statusInicial = relatorioService.iniciarRelatorio(filtro, Locale.forLanguageTag("pt-BR"));
        assertThat(statusInicial.status()).isEqualTo(RelatorioStatus.PENDENTE);
        assertThat(statusInicial.jobId()).isNotBlank();

        RelatorioJobDto concluido = aguardarConclusao(relatorioService, statusInicial.jobId());
        assertThat(concluido.status()).isEqualTo(RelatorioStatus.CONCLUIDO);
        assertThat(concluido.totalRegistros()).isEqualTo(1L);
        assertThat(concluido.registros()).extracting(r -> r.hash()).containsExactly("h-rel-1");
        assertThat(concluido.estatisticas()).hasSize(1);
        assertThat(concluido.estatisticas().getFirst().attackType()).isEqualTo("DDoS");
        assertThat(concluido.mensagemErro()).isNull();
    }

    @Test
    void lancaPrimeiraEtapaNaoRealizadaQuandoTabelaVazia() {
        assertThatThrownBy(() -> relatorioService.iniciarRelatorio(new AtaqueFiltroDto(), Locale.ENGLISH))
                .isInstanceOf(PrimeiraEtapaNaoRealizadaException.class);
    }

    @Test
    void registraEstadoErroQuandoProcessamentoFalha() {
        AtaqueCiberneticoRepository repoComFalha = mock(AtaqueCiberneticoRepository.class);
        when(repoComFalha.countTotalFisico()).thenReturn(1L);
        when(repoComFalha.findAll(any(Specification.class), any(Sort.class)))
                .thenThrow(new RuntimeException("falha simulada no banco"));

        AtaqueService serviceLocal = new AtaqueService(repoComFalha, new HashAtaque(), new ValidadorAtaque());
        Executor executorDireto = Runnable::run;
        RelatorioService relatorioComFalha =
                new RelatorioService(repoComFalha, serviceLocal, messageSource, executorDireto);

        RelatorioStatusDto inicio = relatorioComFalha.iniciarRelatorio(new AtaqueFiltroDto(), Locale.ENGLISH);
        RelatorioJobDto job = relatorioComFalha.consultarRelatorio(inicio.jobId());

        assertThat(job.status()).isEqualTo(RelatorioStatus.ERRO);
        assertThat(job.mensagemErro()).isEqualTo("Failed to process asynchronous report.");
        assertThat(job.registros()).isEmpty();
    }

    @Test
    void exportaCsvComCabecalhoEValoresEscapadosQuandoConcluido() throws Exception {
        AtaqueCibernetico ataque = criarAtaque("h-csv-1", "Malware", 55.5, null);
        ataque.setPayloadData("linha1, \"citada\"\nlinha2");
        repository.save(ataque);

        RelatorioStatusDto status = relatorioService.iniciarRelatorio(null, Locale.forLanguageTag("pt-BR"));
        aguardarConclusao(relatorioService, status.jobId());

        String csv = relatorioService.exportarCsv(status.jobId());
        assertThat(csv).startsWith("id,hash,timestamp,sourceIp,");
        assertThat(csv).contains("h-csv-1");
        assertThat(csv).contains("\"linha1, \"\"citada\"\"\nlinha2\"");
    }

    @Test
    void lanca404ParaJobDesconhecidoE409ParaCsvAntesDeConcluir() {
        assertThatThrownBy(() -> relatorioService.consultarRelatorio("inexistente"))
                .isInstanceOf(RecursoNaoEncontradoException.class);

        repository.save(criarAtaque("h-pendente", "Malware", 10.0, null));
        Executor executorPausado = tarefa -> {
            // Não executa imediatamente para testar job ainda em PENDENTE
        };
        RelatorioService relatorioPausado =
                new RelatorioService(repository, ataqueService, messageSource, executorPausado);

        RelatorioStatusDto inicio = relatorioPausado.iniciarRelatorio(null, Locale.forLanguageTag("pt-BR"));

        assertThatThrownBy(() -> relatorioPausado.exportarCsv(inicio.jobId()))
                .isInstanceOf(RelatorioNaoConcluidoException.class);
    }

    private static RelatorioJobDto aguardarConclusao(RelatorioService service, String jobId)
            throws InterruptedException {
        long limite = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < limite) {
            RelatorioJobDto job = service.consultarRelatorio(jobId);
            if (job.status() == RelatorioStatus.CONCLUIDO || job.status() == RelatorioStatus.ERRO) {
                return job;
            }
            Thread.sleep(25);
        }
        throw new AssertionError("Relatório não concluiu no tempo esperado");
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
