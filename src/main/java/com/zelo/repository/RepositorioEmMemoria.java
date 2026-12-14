package com.zelo.repository;

import com.zelo.model.Entidade;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Repositório simples que guarda tudo em memória (os dados somem ao fechar o programa). */
public class RepositorioEmMemoria<T extends Entidade> implements Repositorio<T> {

    private final Map<Long, T> dados = new LinkedHashMap<>();
    private long proximoId = 1;

    @Override
    public void salvar(T entidade) {
        if (entidade.getId() == null) {
            entidade.setId(proximoId++);
        }
        dados.put(entidade.getId(), entidade);
    }

    @Override
    public Optional<T> buscarPorId(long id) {
        return Optional.ofNullable(dados.get(id));
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public void remover(T entidade) {
        if (entidade.getId() != null) {
            dados.remove(entidade.getId());
        }
    }
}
