package com.ulix11.cyberinsight_explorer.exception;

/**
 * Exceção lançada quando parâmetros de filtro ou paginação são inválidos.
 */
public class FiltroInvalidoException extends RuntimeException {

    private final String codigoMensagem;
    private final Object[] args;

    public FiltroInvalidoException(String codigoMensagem, Object... args) {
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
