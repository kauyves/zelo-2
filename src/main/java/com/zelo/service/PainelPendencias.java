package com.zelo.service;

import com.zelo.enums.StatusManutencao;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * Painel de pendências, ordenado por urgência: VENCIDA, PRÓXIMA e EM DIA.
 *
 * Desempate dentro do mesmo status: menos dias restantes primeiro; depois menos km restantes.
 * (Tarefas sem prazo em dias, só por km, ficam depois das que têm prazo em dias.)
 */
public class PainelPendencias {

    private static final Comparator<ItemPendencia> POR_URGENCIA =
        Comparator.comparing(ItemPendencia::getStatus)
            .thenComparing(ItemPendencia::getDiasRestantes, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(ItemPendencia::getKmRestantes, Comparator.nullsLast(Comparator.naturalOrder()));

    private final TarefaService tarefaService;
    private final Clock relogio;

    public PainelPendencias(TarefaService tarefaService, Clock relogio) {
        this.tarefaService = tarefaService;
        this.relogio = relogio;
    }

    /** Todas as tarefas, da mais urgente para a menos urgente. */
    public List<ItemPendencia> listar() {
        LocalDate hoje = LocalDate.now(relogio);
        return tarefaService.listarTodas().stream()
            .map(t -> new ItemPendencia(t, hoje))
            .sorted(POR_URGENCIA)
            .toList();
    }

    /** Só as VENCIDAS e PRÓXIMAS (as que merecem lembrete). */
    public List<ItemPendencia> listarUrgentes() {
        return listar().stream()
            .filter(i -> i.getStatus() != StatusManutencao.EM_DIA)
            .toList();
    }

    /** Texto pronto para imprimir no console. */
    public String formatar() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== PAINEL DE PENDÊNCIAS — ")
            .append(LocalDate.now(relogio).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
            .append(" ===\n");

        List<ItemPendencia> itens = listar();
        if (itens.isEmpty()) {
            sb.append("(nenhuma tarefa cadastrada)\n");
            return sb.toString();
        }
        int n = 1;
        for (ItemPendencia item : itens) {
            sb.append(String.format("%2d. [%s] %s%n", n++, item.getStatus().getRotulo(), item.getResumo()));
            sb.append("      ").append(item.descreverVencimento()).append('\n');
        }
        return sb.toString();
    }
}
