package com.zelo.exception;

/** Falha ao ler ou gravar no banco de dados (esconde a SQLException da camada de serviço). */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }
}
