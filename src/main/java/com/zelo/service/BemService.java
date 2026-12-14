package com.zelo.service;

import com.zelo.model.Bem;
import com.zelo.model.BemComum;
import com.zelo.model.Carro;
import com.zelo.repository.Repositorio;

import java.util.List;
import java.util.NoSuchElementException;

/** Cadastro e consulta de bens (CadastrarBens). */
public class BemService {

    private final Repositorio<Bem> repositorio;

    public BemService(Repositorio<Bem> repositorio) {
        this.repositorio = repositorio;
    }

    public Carro cadastrarCarro(String nome, String placa, double quilometragemAtual) {
        Carro carro = new Carro(nome, placa, quilometragemAtual);
        boolean placaRepetida = repositorio.listarTodos().stream()
            .filter(b -> b instanceof Carro)
            .map(b -> (Carro) b)
            .anyMatch(c -> c.getPlaca().equals(carro.getPlaca()));
        if (placaRepetida) {
            throw new IllegalArgumentException("Já existe um carro cadastrado com a placa " + carro.getPlaca());
        }
        repositorio.salvar(carro);
        return carro;
    }

    public BemComum cadastrarBemComum(String nome, String local) {
        BemComum bem = new BemComum(nome, local);
        repositorio.salvar(bem);
        return bem;
    }

    /** Atualiza o odômetro de um carro (necessário para o painel refletir os km rodados). */
    public Carro atualizarQuilometragem(long carroId, double novaQuilometragem) {
        Bem bem = buscar(carroId);
        if (!(bem instanceof Carro)) {
            throw new IllegalArgumentException("O bem '" + bem.getNome() + "' não possui quilometragem.");
        }
        Carro carro = (Carro) bem;
        carro.atualizarQuilometragem(novaQuilometragem);
        repositorio.salvar(carro);
        return carro;
    }

    public Bem buscar(long id) {
        return repositorio.buscarPorId(id)
            .orElseThrow(() -> new NoSuchElementException("Bem não encontrado: id " + id));
    }

    public List<Bem> listar() {
        return repositorio.listarTodos();
    }
}
