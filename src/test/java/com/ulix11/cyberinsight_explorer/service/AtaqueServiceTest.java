package com.ulix11.cyberinsight_explorer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ulix11.cyberinsight_explorer.dto.AtaqueFiltroDto;
import com.ulix11.cyberinsight_explorer.dto.AtaqueRequestDto;
import com.ulix11.cyberinsight_explorer.dto.AtaqueResponseDto;
import com.ulix11.cyberinsight_explorer.dto.EstatisticaAtaqueDto;
import com.ulix11.cyberinsight_explorer.exception.FiltroInvalidoException;
import com.ulix11.cyberinsight_explorer.exception.HashDuplicadoException;
import com.ulix11.cyberinsight_explorer.exception.PrimeiraEtapaNaoRealizadaException;
import com.ulix11.cyberinsight_explorer.exception.RecursoNaoEncontradoException;
import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import com.ulix11.cyberinsight_explorer.repository.AtaqueCiberneticoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.InvalidDataAccessResourceUsageException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

class AtaqueServiceTest {

    private AtaqueCiberneticoRepository repository;
    private HashAtaque hashAtaque;
    private ValidadorAtaque validadorAtaque;
    private AtaqueService service;

    @BeforeEach
    void setUp() {
        repository = mock(AtaqueCiberneticoRepository.class);
        hashAtaque = new HashAtaque();
        validadorAtaque = new ValidadorAtaque();
        service = new AtaqueService(repository, hashAtaque, validadorAtaque);
    }

    @Test
    void lancaPrimeiraEtapaNaoRealizadaQuandoTabelaVaziaOuInexistente() {
        when(repository.countTotalFisico()).thenReturn(0L);

        assertThatThrownBy(() -> service.listar(new AtaqueFiltroDto(), 0, 20, Sort.unsorted()))
                .isInstanceOf(PrimeiraEtapaNaoRealizadaException.class);
        assertThatThrownBy(() -> service.buscarEstatisticas())
                .isInstanceOf(PrimeiraEtapaNaoRealizadaException.class);

        when(repository.countTotalFisico())
                .thenThrow(new InvalidDataAccessResourceUsageException("relation ataque_cibernetico does not exist"));

        assertThatThrownBy(() -> service.verificarPrimeiraEtapa())
                .isInstanceOf(PrimeiraEtapaNaoRealizadaException.class);
    }

    @Test
    void retornaPaginaVaziaQuandoExistemFisicosMasTodosExcluidos() {
        when(repository.countTotalFisico()).thenReturn(3L);
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(Page.empty());

        Page<AtaqueResponseDto> pagina = service.listar(new AtaqueFiltroDto(), 0, 20, Sort.unsorted());

        assertThat(pagina.getTotalElements()).isZero();
        assertThat(pagina.getContent()).isEmpty();
    }

    @Test
    void ocultaRegistrosExcluidosLogicamente() {
        when(repository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());
        when(repository.countTotalFisico()).thenReturn(2L);
        AtaqueCibernetico ativo = criarEntidade(1L, "h-ativo", "DDoS");
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(ativo)));
        when(repository.buscarEstatisticasPorTipoAtaque())
                .thenReturn(List.of(new EstatisticaAtaqueDto("DDoS", 1L, 50.0)));

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> service.atualizar(99L, criarRequestValido()))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> service.excluirLogicamente(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);

        Page<AtaqueResponseDto> pagina = service.listar(new AtaqueFiltroDto(), 0, 20, Sort.unsorted());
        assertThat(pagina.getContent()).extracting(AtaqueResponseDto::id).containsExactly(1L);
        assertThat(service.buscarEstatisticas()).extracting(EstatisticaAtaqueDto::attackType)
                .containsExactly("DDoS");
    }

    @Test
    void criaAtaqueComHashESalvaQuandoValido() {
        AtaqueRequestDto dto = criarRequestValido();
        dto.setAlertsWarnings(null);
        when(repository.existsByHash(any())).thenReturn(false);
        when(repository.save(any(AtaqueCibernetico.class))).thenAnswer(inv -> {
            AtaqueCibernetico a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });

        AtaqueResponseDto criado = service.criar(dto);

        ArgumentCaptor<AtaqueCibernetico> captor = ArgumentCaptor.forClass(AtaqueCibernetico.class);
        verify(repository).save(captor.capture());
        AtaqueCibernetico salvo = captor.getValue();

        assertThat(salvo.getHash()).hasSize(64).matches("[0-9a-f]{64}");
        assertThat(salvo.getDeletedAt()).isNull();
        assertThat(salvo.getAlertsWarnings()).isEqualTo("");
        assertThat(criado.id()).isEqualTo(10L);
        assertThat(criado.hash()).isEqualTo(salvo.getHash());
        assertThat(criado.sourceIp()).isEqualTo("103.216.15.12");
    }

    @Test
    void rejeitaCriacaoComHashDuplicado() {
        when(repository.existsByHash(any())).thenReturn(true);

        assertThatThrownBy(() -> service.criar(criarRequestValido()))
                .isInstanceOf(HashDuplicadoException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void atualizaAtaqueAtivoERecalculaHash() {
        AtaqueCibernetico existente = criarEntidade(5L, "hash-antigo", "Malware");
        when(repository.findByIdAndDeletedAtIsNull(5L)).thenReturn(Optional.of(existente));
        when(repository.existsByHashAndIdNot(any(), eq(5L))).thenReturn(false);
        when(repository.save(any(AtaqueCibernetico.class))).thenAnswer(inv -> inv.getArgument(0));

        AtaqueRequestDto dto = criarRequestValido();
        dto.setAttackType("DDoS");

        AtaqueResponseDto atualizado = service.atualizar(5L, dto);

        assertThat(atualizado.attackType()).isEqualTo("DDoS");
        assertThat(atualizado.hash()).isNotEqualTo("hash-antigo").hasSize(64);

        when(repository.existsByHashAndIdNot(any(), eq(5L))).thenReturn(true);
        assertThatThrownBy(() -> service.atualizar(5L, dto))
                .isInstanceOf(HashDuplicadoException.class);
    }

    @Test
    void excluiLogicamentePreenchendoDeletedAtSemDeletarFisicamente() {
        AtaqueCibernetico ativo = criarEntidade(7L, "hash-7", "Malware");
        when(repository.findByIdAndDeletedAtIsNull(7L)).thenReturn(Optional.of(ativo));
        when(repository.save(any(AtaqueCibernetico.class))).thenAnswer(inv -> inv.getArgument(0));

        service.excluirLogicamente(7L);

        assertThat(ativo.getDeletedAt()).isNotNull();
        verify(repository).save(ativo);
        verify(repository, never()).delete(any(AtaqueCibernetico.class));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void rejeitaPaginacaoOuIntervalosDeFiltroInvalidos() {
        assertThatThrownBy(() -> service.listar(new AtaqueFiltroDto(), 0, 0, Sort.unsorted()))
                .isInstanceOf(FiltroInvalidoException.class)
                .satisfies(e -> assertThat(((FiltroInvalidoException) e).getCodigoMensagem())
                        .isEqualTo("erro.filtro.paginacao.size"));

        assertThatThrownBy(() -> service.listar(new AtaqueFiltroDto(), 0, 101, Sort.unsorted()))
                .isInstanceOf(FiltroInvalidoException.class);

        assertThatThrownBy(() -> service.listar(new AtaqueFiltroDto(), -1, 20, Sort.unsorted()))
                .isInstanceOf(FiltroInvalidoException.class)
                .satisfies(e -> assertThat(((FiltroInvalidoException) e).getCodigoMensagem())
                        .isEqualTo("erro.filtro.paginacao.page"));

        AtaqueFiltroDto datasInvalidas = new AtaqueFiltroDto();
        datasInvalidas.setDataInicio(LocalDateTime.of(2024, 1, 2, 0, 0));
        datasInvalidas.setDataFim(LocalDateTime.of(2024, 1, 1, 0, 0));
        assertThatThrownBy(() -> service.listar(datasInvalidas, 0, 20, Sort.unsorted()))
                .isInstanceOf(FiltroInvalidoException.class)
                .satisfies(e -> assertThat(((FiltroInvalidoException) e).getCodigoMensagem())
                        .isEqualTo("erro.filtro.intervalo.data"));

        AtaqueFiltroDto scoresInvalidos = new AtaqueFiltroDto();
        scoresInvalidos.setScoreMin(80.0);
        scoresInvalidos.setScoreMax(20.0);
        assertThatThrownBy(() -> service.listar(scoresInvalidos, 0, 20, Sort.unsorted()))
                .isInstanceOf(FiltroInvalidoException.class)
                .satisfies(e -> assertThat(((FiltroInvalidoException) e).getCodigoMensagem())
                        .isEqualTo("erro.filtro.intervalo.score"));
    }

    private static AtaqueRequestDto criarRequestValido() {
        AtaqueRequestDto dto = new AtaqueRequestDto();
        dto.setTimestamp("2023-05-30 06:33:58");
        dto.setSourceIp("103.216.15.12");
        dto.setDestinationIp("84.9.164.252");
        dto.setSourcePort(31225);
        dto.setDestinationPort(17616);
        dto.setProtocol("ICMP");
        dto.setPacketLength(503);
        dto.setPacketType("Data");
        dto.setTrafficType("HTTP");
        dto.setPayloadData("payload");
        dto.setMalwareIndicators("IoC Detected");
        dto.setAnomalyScores(28.67);
        dto.setAlertsWarnings("");
        dto.setAttackType("Malware");
        dto.setAttackSignature("Known Pattern B");
        dto.setActionTaken("Logged");
        dto.setSeverityLevel("Low");
        dto.setUserInformation("Reyansh Dugal");
        dto.setDeviceInformation("Mozilla/5.0");
        dto.setNetworkSegment("Segment A");
        dto.setGeoLocationData("Jamshedpur, Sikkim");
        dto.setProxyInformation("150.9.97.135");
        dto.setFirewallLogs("Log Data");
        dto.setIdsIpsAlerts("");
        dto.setLogSource("Server");
        return dto;
    }

    private static AtaqueCibernetico criarEntidade(Long id, String hash, String attackType) {
        AtaqueCibernetico a = new AtaqueCibernetico();
        a.setId(id);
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
        a.setAnomalyScores(28.67);
        a.setAlertsWarnings("");
        a.setAttackType(attackType);
        a.setAttackSignature("Known Pattern B");
        a.setActionTaken("Logged");
        a.setSeverityLevel("Low");
        a.setUserInformation("Reyansh Dugal");
        a.setDeviceInformation("Mozilla/5.0");
        a.setNetworkSegment("Segment A");
        a.setGeoLocationData("Jamshedpur, Sikkim");
        a.setProxyInformation("");
        a.setFirewallLogs("");
        a.setIdsIpsAlerts("");
        a.setLogSource("Server");
        return a;
    }
}
