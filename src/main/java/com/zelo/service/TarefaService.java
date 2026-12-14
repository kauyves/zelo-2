package com.zelo.service;

import com.zelo.model.Bem;
import com.zelo.model.TarefaManutencao;
import com.zelo.repository.Repositorio;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Cadastro de tarefas de manutenção de um bem.
 *
 * Os métodos com "dataBase" servem para quando o usuário já fez a manutenção antes
 * de usar o app ("troquei o filtro em março"). Sem dataBase, vale a data de hoje.
 */
public class TarefaService {

    private final Repositorio<TarefaManutencao> repositorio;
    private final BemService bemService;
    private final Clock relogio;

    public TarefaService(Repositorio<TarefaManutencao> repositorio, BemService bemService, Clock relogio) {
        this.repositorio = repositorio;
        this.bemService = bemService;
        this.relogio = relogio;
    }

    public TarefaManutencao cadastrarPorTempo(long bemId, String descricao, int meses) {
        return cadastrarPorTempo(bemId, descricao, meses, LocalDate.now(relogio));
    }

    public TarefaManutencao cadastrarPorTempo(long bemId, String descricao, int meses, LocalDate dataBase) {
        Bem bem = bemService.buscar(bemId);
        return salvar(TarefaManutencao.porTempo(bem, descricao, meses, dataBase));
    }

    /** O primeiro vencimento é a quilometragem atual do carro + o intervalo. */
    public TarefaManutencao cadastrarPorQuilometragem(long bemId, String descricao, double km) {
        Bem bem = bemService.buscar(bemId);
        return salvar(TarefaManutencao.porQuilometragem(bem, descricao, km));
    }

    public TarefaManutencao cadastrarPorAmbos(long bemId, String descricao, int meses, double km) {
        return cadastrarPorAmbos(bemId, descricao, meses, km, LocalDate.now(relogio));
    }

    public TarefaManutencao cadastrarPorAmbos(long bemId, String descricao, int meses, double km,
                                              LocalDate dataBase) {
        Bem bem = bemService.buscar(bemId);
        return salvar(TarefaManutencao.porAmbos(bem, descricao, meses, km, dataBase));
    }

    public TarefaManutencao buscar(long id) {
        return repositorio.buscarPorId(id)
            .orElseThrow(() -> new NoSuchElementException("Tarefa não encontrada: id " + id));
    }

    public void atualizar(TarefaManutencao tarefa) {
        repositorio.salvar(tarefa);
    }

    public List<TarefaManutencao> listarTodas() {
        return repositorio.listarTodos();
    }

    public List<TarefaManutencao> listarPorBem(long bemId) {
        return repositorio.listarTodos().stream()
            .filter(t -> t.getBem().getId() != null && t.getBem().getId() == bemId)
            .toList();
    }

    private TarefaManutencao salvar(TarefaManutencao tarefa) {
        repositorio.salvar(tarefa);
        return tarefa;
    }
}
