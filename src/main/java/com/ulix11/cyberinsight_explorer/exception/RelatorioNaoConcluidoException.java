package com.ulix11.cyberinsight_explorer.exception;

/**
 * Exceção lançada ao tentar baixar CSV de um relatório que ainda não concluiu com sucesso.
 */
public class RelatorioNaoConcluidoException extends RuntimeException {

    private final String jobId;

    public RelatorioNaoConcluidoException(String jobId) {
        super("Relatório ainda não concluído: " + jobId);
        this.jobId = jobId;
    }

    public String getJobId() {
        return jobId;
    }
}
