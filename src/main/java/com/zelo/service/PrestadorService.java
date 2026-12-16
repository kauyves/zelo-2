package com.zelo.service;

import com.zelo.exception.PrestadorNaoEncontradoException;
import com.zelo.model.PrestadorServico;
import com.zelo.repository.Repositorio;

import java.util.List;

/** Cadastro e consulta de prestadores (RF06). A busca por localização fica em BuscaPrestadoresFacade. */
public class PrestadorService {

    private final Repositorio<PrestadorServico> repositorio;

    public PrestadorService(Repositorio<PrestadorServico> repositorio) {
        this.repositorio = repositorio;
    }

    /** Cadastro simples (categoria OUTRO, sem localização nem nota). */
    public PrestadorServico cadastrar(String nome, String telefone, String descricaoServico, String endereco) {
        return cadastrar(new PrestadorServico(nome, telefone, descricaoServico, endereco));
    }

    /** Cadastro completo: use PrestadorServico.Builder para montar o prestador. */
    public PrestadorServico cadastrar(PrestadorServico prestador) {
        if (prestador == null) {
            throw new IllegalArgumentException("O prestador é obrigatório.");
        }
        repositorio.salvar(prestador);
        return prestador;
    }

    public PrestadorServico buscar(long id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> new PrestadorNaoEncontradoException(id));
    }

    public List<PrestadorServico> listar() {
        return repositorio.listarTodos();
    }
}
