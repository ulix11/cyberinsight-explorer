package com.ulix11.cyberinsight_explorer.service;

import com.ulix11.cyberinsight_explorer.dto.AtaqueRequestDto;
import com.ulix11.cyberinsight_explorer.exception.ValidacaoAtaqueException;
import com.ulix11.cyberinsight_explorer.exception.ValidacaoAtaqueException.DetalheErro;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Valida os 7 campos tipados obrigatórios definidos no Projeto 1, aceitando vazio nos 18 textos.
 */
@Component
public class ValidadorAtaque {

    private static final DateTimeFormatter FORMATTER_ESTRITO =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final Pattern PADRAO_IPV4 = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$");

    public LocalDateTime validar(AtaqueRequestDto dto) {
        if (dto == null) {
            throw new ValidacaoAtaqueException(List.of(new DetalheErro("erro.validacao.payload")));
        }

        List<DetalheErro> erros = new ArrayList<>();
        LocalDateTime timestamp = parseTimestamp(dto.getTimestamp(), erros);
        validarIp(dto.getSourceIp(), "erro.validacao.sourceIp", erros);
        validarIp(dto.getDestinationIp(), "erro.validacao.destinationIp", erros);
        validarPorta(dto.getSourcePort(), "erro.validacao.sourcePort", erros);
        validarPorta(dto.getDestinationPort(), "erro.validacao.destinationPort", erros);

        if (dto.getPacketLength() == null || dto.getPacketLength() < 0) {
            erros.add(new DetalheErro("erro.validacao.packetLength"));
        }
        if (dto.getAnomalyScores() == null
                || !Double.isFinite(dto.getAnomalyScores())
                || dto.getAnomalyScores() < 0.0) {
            erros.add(new DetalheErro("erro.validacao.anomalyScores"));
        }

        if (!erros.isEmpty()) {
            throw new ValidacaoAtaqueException(erros);
        }
        return timestamp;
    }

    private static LocalDateTime parseTimestamp(String valor, List<DetalheErro> erros) {
        if (valor == null || valor.isBlank()) {
            erros.add(new DetalheErro("erro.validacao.timestamp"));
            return null;
        }
        try {
            return LocalDateTime.parse(valor.trim(), FORMATTER_ESTRITO);
        } catch (DateTimeParseException e) {
            erros.add(new DetalheErro("erro.validacao.timestamp"));
            return null;
        }
    }

    private static void validarIp(String ip, String codigoErro, List<DetalheErro> erros) {
        if (ip == null || !PADRAO_IPV4.matcher(ip.trim()).matches()) {
            erros.add(new DetalheErro(codigoErro));
        }
    }

    private static void validarPorta(Integer porta, String codigoErro, List<DetalheErro> erros) {
        if (porta == null || porta < 0 || porta > 65535) {
            erros.add(new DetalheErro(codigoErro));
        }
    }
}
