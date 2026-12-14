package com.zelo.repository;

import com.zelo.model.Entidade;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de armazenamento. Hoje existe só a versão em memória;
 * no futuro, uma versão com banco (SQLite/Room/JDBC) implementa a mesma interface
 * sem que os services precisem mudar.
 */
public interface Repositorio<T extends Entidade> {

    /** Salva a entidade; se ainda não tem id, gera um. */
    void salvar(T entidade);

    Optional<T> buscarPorId(long id);

    List<T> listarTodos();

    void remover(T entidade);
}
