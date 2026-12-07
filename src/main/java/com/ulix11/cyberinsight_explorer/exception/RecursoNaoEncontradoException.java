package com.ulix11.cyberinsight_explorer.exception;

/**
 * Exceção lançada quando um registro de ataque ou relatório não existe (ou foi excluído logicamente).
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    private final String codigoMensagem;
    private final Object[] args;

    public RecursoNaoEncontradoException(String codigoMensagem, Object... args) {
        super(codigoMensagem);
        this.codigoMensagem = codigoMensagem;
        this.args = args;
    }

    public String getCodigoMensagem() {
        return codigoMensagem;
    }

    public Object[] getArgs() {
        return args;
    }
}
