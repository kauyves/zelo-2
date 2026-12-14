package com.zelo.service;

import com.zelo.model.PrestadorServico;
import com.zelo.repository.Repositorio;

import java.util.List;
import java.util.NoSuchElementException;

/** Cadastro de prestadores. (A busca por localização fica para a próxima etapa.) */
public class PrestadorService {

    private final Repositorio<PrestadorServico> repositorio;

    public PrestadorService(Repositorio<PrestadorServico> repositorio) {
        this.repositorio = repositorio;
    }

    public PrestadorServico cadastrar(String nome, String telefone, String descricaoServico, String endereco) {
        PrestadorServico prestador = new PrestadorServico(nome, telefone, descricaoServico, endereco);
        repositorio.salvar(prestador);
        return prestador;
    }

    public PrestadorServico buscar(long id) {
        return repositorio.buscarPorId(id)
            .orElseThrow(() -> new NoSuchElementException("Prestador não encontrado: id " + id));
    }

    public List<PrestadorServico> listar() {
        return repositorio.listarTodos();
    }
}
