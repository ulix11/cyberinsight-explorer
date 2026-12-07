package com.ulix11.cyberinsight_explorer.exception;

/**
 * Exceção lançada quando o cálculo de hash SHA-256 colide com outro registro na tabela.
 */
public class HashDuplicadoException extends RuntimeException {

    public HashDuplicadoException() {
        super("Já existe um registro de ataque com o mesmo hash");
    }
}
