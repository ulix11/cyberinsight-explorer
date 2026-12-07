package com.ulix11.cyberinsight_explorer.exception;

import java.util.List;

/**
 * Exceção lançada quando os campos tipados de um ataque violam o contrato do Projeto 1.
 */
public class ValidacaoAtaqueException extends RuntimeException {

    public record DetalheErro(String codigo, Object... args) {
    }

    private final List<DetalheErro> detalhes;

    public ValidacaoAtaqueException(List<DetalheErro> detalhes) {
        super("Falha de validação nos campos do ataque");
        this.detalhes = List.copyOf(detalhes);
    }

    public List<DetalheErro> getDetalhes() {
        return detalhes;
    }
}
