package com.zelo.enums;

/**
 * Situação de uma tarefa de manutenção.
 * A ORDEM dos valores define a urgência (VENCIDA é a mais urgente),
 * por isso o painel pode ordenar usando compareTo / ordinal.
 */

public enum StatusManutencao {
    VENCIDA("VENCIDA"),
    PROXIMA("PRÓXIMA"),
    EM_DIA("EM DIA");

    private final String rotulo;

    StatusManutencao(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
