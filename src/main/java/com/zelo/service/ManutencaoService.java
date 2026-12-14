package com.zelo.service;

import com.zelo.model.Bem;
import com.zelo.model.Manutencao;
import com.zelo.model.PrestadorServico;
import com.zelo.model.TarefaManutencao;
import com.zelo.repository.Repositorio;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Registro de manutenções realizadas e recálculo do próximo vencimento. */
public class ManutencaoService {

    private final Repositorio<Manutencao> repositorio;
    private final TarefaService tarefaService;
    private final BemService bemService;
    private final PrestadorService prestadorService;
    private final Clock relogio;

    public ManutencaoService(Repositorio<Manutencao> repositorio, TarefaService tarefaService,
                             BemService bemService, PrestadorService prestadorService, Clock relogio) {
        this.repositorio = repositorio;
        this.tarefaService = tarefaService;
        this.bemService = bemService;
        this.prestadorService = prestadorService;
        this.relogio = relogio;
    }

    /**
     * Registra uma manutenção realizada.
     *
     * @param quilometragem km do carro na ocasião (obrigatória para carro; ignorada para outros bens)
     * @param prestadorId   id do prestador, ou null se foi o próprio usuário que fez
     */
    public Manutencao registrar(long tarefaId, LocalDate data, Double quilometragem,
                                double custo, Long prestadorId, String observacao) {
        TarefaManutencao tarefa = tarefaService.buscar(tarefaId);
        Bem bem = tarefa.getBem();

        // 1) Validações (antes de alterar qualquer coisa)
        if (data == null) {
            throw new IllegalArgumentException("A data da manutenção é obrigatória.");
        }
        if (data.isAfter(LocalDate.now(relogio))) {
            throw new IllegalArgumentException("A data da manutenção não pode estar no futuro.");
        }
        Double kmRegistrada = null;
        if (bem.possuiQuilometragem()) {
            if (quilometragem == null) {
                throw new IllegalArgumentException("Informe a quilometragem do carro na manutenção.");
            }
            kmRegistrada = quilometragem;
        }
        PrestadorServico prestador = prestadorId == null ? null : prestadorService.buscar(prestadorId);
        Manutencao manutencao = new Manutencao(tarefa, data, kmRegistrada, custo, prestador, observacao);

        // 2) Efeitos: atualiza odômetro (rejeita km menor que a atual), recalcula vencimento, salva
        if (kmRegistrada != null) {
            bemService.atualizarQuilometragem(bem.getId(), kmRegistrada);
        }
        tarefa.recalcularProximoVencimento(data, kmRegistrada);
        tarefaService.atualizar(tarefa);
        repositorio.salvar(manutencao);
        return manutencao;
    }

    /** Histórico de uma tarefa, da manutenção mais recente para a mais antiga. */
    public List<Manutencao> historico(long tarefaId) {
        return repositorio.listarTodos().stream()
            .filter(m -> m.getTarefa().getId() != null && m.getTarefa().getId() == tarefaId)
            .sorted(Comparator.comparing(Manutencao::getData).reversed())
            .toList();
    }
}
