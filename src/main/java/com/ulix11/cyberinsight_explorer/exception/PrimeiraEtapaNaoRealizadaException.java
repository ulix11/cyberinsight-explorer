package com.ulix11.cyberinsight_explorer.exception;

/**
 * Exceção lançada quando a tabela {@code ataque_cibernetico} ainda não existe ou não possui
 * registros físicos importados pelo Projeto 1.
 */
public class PrimeiraEtapaNaoRealizadaException extends RuntimeException {

    public PrimeiraEtapaNaoRealizadaException() {
        super("A primeira etapa (importação pelo Projeto 1) ainda não foi realizada");
    }
}
