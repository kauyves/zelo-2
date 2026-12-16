package com.zelo.prestadores;

/**
 * Padrão: Command (comportamental) — interface do comando.
 *
 * Cada ação sobre os favoritos vira um objeto que sabe se executar e se desfazer (RF09).
 */
// Padrão: Command
public interface Comando {

    /** Executa a ação. Devolve true se algo realmente mudou (ex.: favoritar quem já é favorito não muda nada). */
    boolean executar();

    /** Desfaz o que {@link #executar()} fez. Não faz nada se a execução não mudou nada. */
    void desfazer();
}
