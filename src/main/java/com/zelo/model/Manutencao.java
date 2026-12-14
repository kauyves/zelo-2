package com.zelo.model;

import java.time.LocalDate;

// Registro de uma manutenção que JÁ foi realizada (histórico de uma tarefa).
public class Manutencao extends Entidade {

    private final TarefaManutencao tarefa;
    private final LocalDate data;
    private final Double quilometragem; // null para bens sem quilometragem
    private final double custo;
    private final PrestadorServico prestador; // opcional
    private final String observacao;

    public Manutencao(TarefaManutencao tarefa, LocalDate data, Double quilometragem,
                      double custo, PrestadorServico prestador, String observacao) {
        if (tarefa == null) {
            throw new IllegalArgumentException("A tarefa é obrigatória.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data da manutenção é obrigatória.");
        }
        if (custo < 0) {
            throw new IllegalArgumentException("O custo não pode ser negativo.");
        }
        this.tarefa = tarefa;
        this.data = data;
        this.quilometragem = quilometragem;
        this.custo = custo;
        this.prestador = prestador;
        this.observacao = observacao;
    }

    public TarefaManutencao getTarefa() {
        return tarefa;
    }

    public LocalDate getData() {
        return data;
    }

    public Double getQuilometragem() {
        return quilometragem;
    }

    public double getCusto() {
        return custo;
    }

    public PrestadorServico getPrestador() {
        return prestador;
    }

    public String getObservacao() {
        return observacao;
    }
}
