package com.ulix11.cyberinsight_explorer.service;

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
import com.ulix11.cyberinsight_explorer.repository.AtaqueSpecification;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.InvalidDataAccessResourceUsageException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orquestra regras de consulta, CRUD com exclusão lógica, estatísticas e verificação da 1ª etapa.
 */
@Service
public class AtaqueService {

    private static final int TAMANHO_MIN_PAGINA = 1;
    private static final int TAMANHO_MAX_PAGINA = 100;

    private final AtaqueCiberneticoRepository repository;
    private final HashAtaque hashAtaque;
    private final ValidadorAtaque validadorAtaque;

    public AtaqueService(
            AtaqueCiberneticoRepository repository,
            HashAtaque hashAtaque,
            ValidadorAtaque validadorAtaque) {
        this.repository = repository;
        this.hashAtaque = hashAtaque;
        this.validadorAtaque = validadorAtaque;
    }

    @Transactional(readOnly = true)
    public Page<AtaqueResponseDto> listar(AtaqueFiltroDto filtro, int page, int size, Sort sort) {
        validarPaginacao(page, size);
        validarFiltros(filtro);
        verificarPrimeiraEtapa();

        Sort sortEfetivo = (sort == null || sort.isUnsorted())
                ? Sort.by(Sort.Direction.ASC, "id")
                : sort;
        Pageable pageable = PageRequest.of(page, size, sortEfetivo);
        return repository.findAll(AtaqueSpecification.comFiltros(filtro), pageable)
                .map(AtaqueResponseDto::from);
    }

    @Transactional(readOnly = true)
    public AtaqueResponseDto buscarPorId(Long id) {
        AtaqueCibernetico ataque = buscarAtivoOuFalhar(id);
        return AtaqueResponseDto.from(ataque);
    }

    @Transactional
    public AtaqueResponseDto criar(AtaqueRequestDto dto) {
        LocalDateTime timestamp = validadorAtaque.validar(dto);
        AtaqueCibernetico ataque = new AtaqueCibernetico();
        preencherCampos(ataque, dto, timestamp);

        String hash = hashAtaque.calcular(ataque);
        if (repository.existsByHash(hash)) {
            throw new HashDuplicadoException();
        }
        ataque.setHash(hash);
        return AtaqueResponseDto.from(repository.save(ataque));
    }

    @Transactional
    public AtaqueResponseDto atualizar(Long id, AtaqueRequestDto dto) {
        AtaqueCibernetico ataque = buscarAtivoOuFalhar(id);
        LocalDateTime timestamp = validadorAtaque.validar(dto);
        preencherCampos(ataque, dto, timestamp);

        String hash = hashAtaque.calcular(ataque);
        if (repository.existsByHashAndIdNot(hash, id)) {
            throw new HashDuplicadoException();
        }
        ataque.setHash(hash);
        return AtaqueResponseDto.from(repository.save(ataque));
    }

    @Transactional
    public void excluirLogicamente(Long id) {
        AtaqueCibernetico ataque = buscarAtivoOuFalhar(id);
        ataque.setDeletedAt(LocalDateTime.now());
        repository.save(ataque);
    }

    @Transactional(readOnly = true)
    public List<EstatisticaAtaqueDto> buscarEstatisticas() {
        verificarPrimeiraEtapa();
        return repository.buscarEstatisticasPorTipoAtaque();
    }

    public void verificarPrimeiraEtapa() {
        try {
            if (repository.countTotalFisico() == 0) {
                throw new PrimeiraEtapaNaoRealizadaException();
            }
        } catch (InvalidDataAccessResourceUsageException ex) {
            throw new PrimeiraEtapaNaoRealizadaException();
        }
    }

    public void validarFiltros(AtaqueFiltroDto filtro) {
        if (filtro == null) {
            return;
        }
        if (filtro.getDataInicio() != null
                && filtro.getDataFim() != null
                && filtro.getDataInicio().isAfter(filtro.getDataFim())) {
            throw new FiltroInvalidoException("erro.filtro.intervalo.data");
        }
        if (filtro.getScoreMin() != null
                && filtro.getScoreMax() != null
                && filtro.getScoreMin() > filtro.getScoreMax()) {
            throw new FiltroInvalidoException("erro.filtro.intervalo.score");
        }
    }

    private static void validarPaginacao(int page, int size) {
        if (page < 0) {
            throw new FiltroInvalidoException("erro.filtro.paginacao.page");
        }
        if (size < TAMANHO_MIN_PAGINA || size > TAMANHO_MAX_PAGINA) {
            throw new FiltroInvalidoException("erro.filtro.paginacao.size");
        }
    }

    private AtaqueCibernetico buscarAtivoOuFalhar(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("erro.nao.encontrado", id));
    }

    private static void preencherCampos(
            AtaqueCibernetico ataque, AtaqueRequestDto dto, LocalDateTime timestamp) {
        ataque.setTimestamp(timestamp);
        ataque.setSourceIp(dto.getSourceIp().trim());
        ataque.setDestinationIp(dto.getDestinationIp().trim());
        ataque.setSourcePort(dto.getSourcePort());
        ataque.setDestinationPort(dto.getDestinationPort());
        ataque.setProtocol(textoOuVazio(dto.getProtocol()));
        ataque.setPacketLength(dto.getPacketLength());
        ataque.setPacketType(textoOuVazio(dto.getPacketType()));
        ataque.setTrafficType(textoOuVazio(dto.getTrafficType()));
        ataque.setPayloadData(textoOuVazio(dto.getPayloadData()));
        ataque.setMalwareIndicators(textoOuVazio(dto.getMalwareIndicators()));
        ataque.setAnomalyScores(dto.getAnomalyScores());
        ataque.setAlertsWarnings(textoOuVazio(dto.getAlertsWarnings()));
        ataque.setAttackType(textoOuVazio(dto.getAttackType()));
        ataque.setAttackSignature(textoOuVazio(dto.getAttackSignature()));
        ataque.setActionTaken(textoOuVazio(dto.getActionTaken()));
        ataque.setSeverityLevel(textoOuVazio(dto.getSeverityLevel()));
        ataque.setUserInformation(textoOuVazio(dto.getUserInformation()));
        ataque.setDeviceInformation(textoOuVazio(dto.getDeviceInformation()));
        ataque.setNetworkSegment(textoOuVazio(dto.getNetworkSegment()));
        ataque.setGeoLocationData(textoOuVazio(dto.getGeoLocationData()));
        ataque.setProxyInformation(textoOuVazio(dto.getProxyInformation()));
        ataque.setFirewallLogs(textoOuVazio(dto.getFirewallLogs()));
        ataque.setIdsIpsAlerts(textoOuVazio(dto.getIdsIpsAlerts()));
        ataque.setLogSource(textoOuVazio(dto.getLogSource()));
    }

    private static String textoOuVazio(String valor) {
        return valor == null ? "" : valor;
    }
}
