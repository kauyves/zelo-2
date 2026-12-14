package com.zelo.service;

import com.zelo.enums.StatusManutencao;
import com.zelo.model.TarefaManutencao;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Uma linha do painel: uma tarefa + sua situação calculada para uma data. */
public class ItemPendencia {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TarefaManutencao tarefa;
    private final StatusManutencao status;
    private final Long diasRestantes;  // null se a tarefa não usa tempo
    private final Double kmRestantes;  // null se a tarefa não usa km

    public ItemPendencia(TarefaManutencao tarefa, LocalDate hoje) {
        this.tarefa = tarefa;
        this.status = tarefa.avaliar(hoje);
        this.diasRestantes = tarefa.diasRestantes(hoje);
        this.kmRestantes = tarefa.kmRestantes();
    }

    public TarefaManutencao getTarefa() {
        return tarefa;
    }

    public StatusManutencao getStatus() {
        return status;
    }

    public Long getDiasRestantes() {
        return diasRestantes;
    }

    public Double getKmRestantes() {
        return kmRestantes;
    }

    /** Ex.: "Troca de óleo — Gol (placa ABC1D23)". */
    public String getResumo() {
        return tarefa.toString();
    }

    /** Ex.: "vence em 6 dia(s) (20/12/2026) | faltam 300 km (limite 55.000 km)". */
    public String descreverVencimento() {
        List<String> partes = new ArrayList<>();
        if (diasRestantes != null) {
            String data = tarefa.getProximaData().format(DATA);
            if (diasRestantes < 0) {
                partes.add("venceu há " + (-diasRestantes) + " dia(s) (" + data + ")");
            } else if (diasRestantes == 0) {
                partes.add("vence hoje (" + data + ")");
            } else {
                partes.add("vence em " + diasRestantes + " dia(s) (" + data + ")");
            }
        }
        if (kmRestantes != null) {
            String limite = formatarKm(tarefa.getProximaQuilometragem());
            if (kmRestantes < 0) {
                partes.add("passou " + formatarKm(-kmRestantes) + " km do limite de " + limite + " km");
            } else {
                partes.add("faltam " + formatarKm(kmRestantes) + " km (limite " + limite + " km)");
            }
        }
        return String.join(" | ", partes);
    }

    private static String formatarKm(double km) {
        return NumberFormat.getIntegerInstance(PT_BR).format(km);
    }
}
