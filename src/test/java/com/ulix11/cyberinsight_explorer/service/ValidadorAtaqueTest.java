package com.ulix11.cyberinsight_explorer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ulix11.cyberinsight_explorer.dto.AtaqueRequestDto;
import com.ulix11.cyberinsight_explorer.exception.ValidacaoAtaqueException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ValidadorAtaqueTest {

    private final ValidadorAtaque validador = new ValidadorAtaque();

    @Test
    void aceitaRegistroValidoInclusiveTextosVaziosELimitesDePorta() {
        AtaqueRequestDto dto = criarDtoValido();
        dto.setSourcePort(0);
        dto.setDestinationPort(65535);
        dto.setPacketLength(0);
        dto.setAnomalyScores(0.0);
        dto.setProtocol("");
        dto.setPayloadData(null);
        dto.setAlertsWarnings("");
        dto.setIdsIpsAlerts(null);

        LocalDateTime parsed = validador.validar(dto);

        assertThat(parsed).isEqualTo(LocalDateTime.of(2023, 5, 30, 6, 33, 58));
    }

    @Test
    void rejeitaTimestampInvalidoOuDataInexistente() {
        AtaqueRequestDto formatoInvalido = criarDtoValido();
        formatoInvalido.setTimestamp("30/05/2023 06:33:58");

        assertThatThrownBy(() -> validador.validar(formatoInvalido))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .contains("erro.validacao.timestamp"));

        AtaqueRequestDto dataInexistente = criarDtoValido();
        dataInexistente.setTimestamp("2023-02-30 10:00:00");

        assertThatThrownBy(() -> validador.validar(dataInexistente))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .contains("erro.validacao.timestamp"));
    }

    @Test
    void rejeitaIpOrigemOuDestinoInvalido() {
        AtaqueRequestDto origemInvalida = criarDtoValido();
        origemInvalida.setSourceIp("256.0.0.1");

        assertThatThrownBy(() -> validador.validar(origemInvalida))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .contains("erro.validacao.sourceIp"));

        AtaqueRequestDto destinoInvalido = criarDtoValido();
        destinoInvalido.setDestinationIp("10.0.1");

        assertThatThrownBy(() -> validador.validar(destinoInvalido))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .contains("erro.validacao.destinationIp"));
    }

    @Test
    void rejeitaPortasForaDaFaixaPermitida() {
        AtaqueRequestDto portaNegativa = criarDtoValido();
        portaNegativa.setSourcePort(-1);

        assertThatThrownBy(() -> validador.validar(portaNegativa))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .contains("erro.validacao.sourcePort"));

        AtaqueRequestDto portaAcima = criarDtoValido();
        portaAcima.setDestinationPort(65536);

        assertThatThrownBy(() -> validador.validar(portaAcima))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .contains("erro.validacao.destinationPort"));
    }

    @Test
    void rejeitaPacketLengthNegativo() {
        AtaqueRequestDto dto = criarDtoValido();
        dto.setPacketLength(-1);

        assertThatThrownBy(() -> validador.validar(dto))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .contains("erro.validacao.packetLength"));
    }

    @Test
    void rejeitaAnomalyScoresNegativoOuNaoFinito() {
        AtaqueRequestDto negativo = criarDtoValido();
        negativo.setAnomalyScores(-0.1);

        assertThatThrownBy(() -> validador.validar(negativo))
                .isInstanceOf(ValidacaoAtaqueException.class);

        AtaqueRequestDto nan = criarDtoValido();
        nan.setAnomalyScores(Double.NaN);

        assertThatThrownBy(() -> validador.validar(nan))
                .isInstanceOf(ValidacaoAtaqueException.class);

        AtaqueRequestDto infinito = criarDtoValido();
        infinito.setAnomalyScores(Double.POSITIVE_INFINITY);

        assertThatThrownBy(() -> validador.validar(infinito))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .contains("erro.validacao.anomalyScores"));
    }

    @Test
    void rejeitaCamposTipadosAusentesOuVazios() {
        AtaqueRequestDto dto = new AtaqueRequestDto();

        assertThatThrownBy(() -> validador.validar(dto))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .containsExactlyInAnyOrder(
                                "erro.validacao.timestamp",
                                "erro.validacao.sourceIp",
                                "erro.validacao.destinationIp",
                                "erro.validacao.sourcePort",
                                "erro.validacao.destinationPort",
                                "erro.validacao.packetLength",
                                "erro.validacao.anomalyScores"));
    }

    @Test
    void rejeitaDtoNulo() {
        assertThatThrownBy(() -> validador.validar(null))
                .isInstanceOf(ValidacaoAtaqueException.class)
                .satisfies(ex -> assertThat(((ValidacaoAtaqueException) ex).getDetalhes())
                        .extracting(ValidacaoAtaqueException.DetalheErro::codigo)
                        .contains("erro.validacao.payload"));
    }

    private static AtaqueRequestDto criarDtoValido() {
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
        dto.setPayloadData("Payload");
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
}
