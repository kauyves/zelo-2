package com.zelo.enums;

/** Regra que define quando uma tarefa de manutenção vence. */
public enum TipoPeriodicidade {
    /** Vence após X meses. */
    TEMPO,
    /** Vence após X km rodados (só faz sentido para bens com quilometragem, ex.: carro). */
    QUILOMETRAGEM,
    /** Vence o que ocorrer primeiro: o prazo em meses OU a quilometragem. */
    AMBOS
}
