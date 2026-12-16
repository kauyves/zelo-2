package com.zelo.exception;

import java.util.NoSuchElementException;

/**
 * Lançada quando se procura um prestador por um id que não existe.
 * Estende NoSuchElementException para continuar compatível com quem já tratava essa exceção.
 */
public class PrestadorNaoEncontradoException extends NoSuchElementException {

    private final long id;

    public PrestadorNaoEncontradoException(long id) {
        super("Prestador não encontrado: id " + id);
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
