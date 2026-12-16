package com.zelo.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.zelo.enums.StatusManutencao;
import com.zelo.enums.TipoPeriodicidade;

/**
 * Tarefa de manutenção de um bem, com regra de periodicidade (tempo, km ou ambos).
 *
 * Esta classe NÃO sabe nada sobre lembretes/canais: ela só calcula vencimento e status.
 * Por isso, novos canais de lembrete não exigem alterar este código.
 *
 * Regras de status (usadas em {@link #avaliar(LocalDate)}):
 *  - VENCIDA: passou da data (dias restantes &lt; 0) OU passou da km (km restantes &lt; 0)
 *  - PRÓXIMA: faltam até 30 dias OU até 500 km (inclusive)
 *  - EM DIA : o resto
 * Com periodicidade AMBOS vale o que vencer primeiro (o pior dos dois critérios).
 */

public final class TarefaManutencao extends Entidade {

    public static final int LIMITE_DIAS_PROXIMA = 30;
    public static final double LIMITE_KM_PROXIMA = 500;

    private final Bem bem;
    private final String descricao;
    private final TipoPeriodicidade tipoPeriodicidade;
    private final int intervaloMeses;      // 0 quando a regra não usa tempo
    private final double intervaloKm;      // 0 quando a regra não usa km

    private LocalDate proximaData;         // null quando a regra não usa tempo
    private Double proximaQuilometragem;   // null quando a regra não usa km

    private TarefaManutencao(Bem bem, String descricao, TipoPeriodicidade tipo,
                             int intervaloMeses, double intervaloKm, LocalDate dataBase) {
        if (bem == null) {
            throw new IllegalArgumentException("O bem da tarefa é obrigatório.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição da tarefa é obrigatória.");
        }
        this.bem = bem;
        this.descricao = descricao.trim();
        this.tipoPeriodicidade = tipo;
        this.intervaloMeses = intervaloMeses;
        this.intervaloKm = intervaloKm;

        if (usaTempo()) {
            if (intervaloMeses <= 0) {
                throw new IllegalArgumentException("O intervalo em meses deve ser maior que zero.");
            }
            if (dataBase == null) {
                throw new IllegalArgumentException("A data base é obrigatória.");
            }
        }
        if (usaQuilometragem()) {
            if (intervaloKm <= 0) {
                throw new IllegalArgumentException("O intervalo em km deve ser maior que zero.");
            }
            if (!bem.possuiQuilometragem()) {
                throw new IllegalArgumentException(
                    "Periodicidade por quilometragem só é válida para bens com quilometragem (carro).");
            }
        }
        // Primeiro vencimento: a partir da data base e da km atual do bem.
        calcularProximoVencimento(dataBase, usaQuilometragem() ? bem.getQuilometragemAtual() : null);
    }

    // ---------- Fábricas (uma por tipo de regra) ----------

    public static TarefaManutencao porTempo(Bem bem, String descricao, int meses, LocalDate dataBase) {
        return new TarefaManutencao(bem, descricao, TipoPeriodicidade.TEMPO, meses, 0, dataBase);
    }

    public static TarefaManutencao porQuilometragem(Bem bem, String descricao, double km) {
        return new TarefaManutencao(bem, descricao, TipoPeriodicidade.QUILOMETRAGEM, 0, km, null);
    }

    public static TarefaManutencao porAmbos(Bem bem, String descricao, int meses, double km, LocalDate dataBase) {
        return new TarefaManutencao(bem, descricao, TipoPeriodicidade.AMBOS, meses, km, dataBase);
    }

    /**
     * Reconstrói uma tarefa que já estava salva (usado pela camada de persistência).
     * Não recalcula o vencimento: usa exatamente a data e a km gravadas.
     */
    public static TarefaManutencao restaurar(Bem bem, String descricao, TipoPeriodicidade tipo,
                                             int meses, double km, LocalDate proximaData, Double proximaKm) {
        LocalDate dataBase = tipo == TipoPeriodicidade.QUILOMETRAGEM ? null : proximaData;
        TarefaManutencao tarefa = new TarefaManutencao(bem, descricao, tipo, meses, km, dataBase);
        tarefa.proximaData = proximaData;
        tarefa.proximaQuilometragem = proximaKm;
        return tarefa;
    }

    // ---------- Vencimento ----------

    public boolean usaTempo() {
        return tipoPeriodicidade != TipoPeriodicidade.QUILOMETRAGEM;
    }

    public boolean usaQuilometragem() {
        return tipoPeriodicidade != TipoPeriodicidade.TEMPO;
    }

    /**
     * Recalcula o próximo vencimento a partir de uma manutenção realizada.
     *
     * @param dataRealizacao       data em que foi feita
     * @param quilometragemFeita   km do bem na ocasião (obrigatória se a regra usa km)
     */
    public void recalcularProximoVencimento(LocalDate dataRealizacao, Double quilometragemFeita) {
        calcularProximoVencimento(dataRealizacao, quilometragemFeita);
    }

    private void calcularProximoVencimento(LocalDate data, Double km) {
        if (usaTempo()) {
            this.proximaData = data.plusMonths(intervaloMeses);
        }
        if (usaQuilometragem()) {
            if (km == null) {
                throw new IllegalArgumentException("A quilometragem é obrigatória para esta tarefa.");
            }
            this.proximaQuilometragem = km + intervaloKm;
        }
    }

    // ---------- Situação ----------

    // Dias até o vencimento (negativo = já passou), ou null se a regra não usa tempo.
    public Long diasRestantes(LocalDate hoje) {
        return usaTempo() ? ChronoUnit.DAYS.between(hoje, proximaData) : null;
    }

    // Km até o vencimento (negativo = já passou), ou null se a regra não usa km.
    public Double kmRestantes() {
        return usaQuilometragem() ? proximaQuilometragem - bem.getQuilometragemAtual() : null;
    }

    public StatusManutencao avaliar(LocalDate hoje) {
        Long dias = diasRestantes(hoje);
        Double km = kmRestantes();

        if ((dias != null && dias < 0) || (km != null && km < 0)) {
            return StatusManutencao.VENCIDA;
        }
        if ((dias != null && dias <= LIMITE_DIAS_PROXIMA) || (km != null && km <= LIMITE_KM_PROXIMA)) {
            return StatusManutencao.PROXIMA;
        }
        return StatusManutencao.EM_DIA;
    }

    // ---------- Getters ----------

    public Bem getBem() {
        return bem;
    }

    public String getDescricao() {
        return descricao;
    }

    public TipoPeriodicidade getTipoPeriodicidade() {
        return tipoPeriodicidade;
    }

    public int getIntervaloMeses() {
        return intervaloMeses;
    }

    public double getIntervaloKm() {
        return intervaloKm;
    }

    public LocalDate getProximaData() {
        return proximaData;
    }

    public Double getProximaQuilometragem() {
        return proximaQuilometragem;
    }

    @Override
    public String toString() {
        return descricao + " — " + bem;
    }
}