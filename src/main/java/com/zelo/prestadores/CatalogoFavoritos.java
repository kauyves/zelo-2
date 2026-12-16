package com.zelo.prestadores;

import java.util.List;

/** Onde os favoritos ficam guardados (em memória ou no banco). É o "receptor" dos comandos. */
// Padrão: Command
public interface CatalogoFavoritos {

    /** Adiciona o prestador aos favoritos. Devolve false se ele já era favorito. */
    boolean adicionar(long prestadorId);

    /** Remove o prestador dos favoritos. Devolve false se ele não era favorito. */
    boolean remover(long prestadorId);

    /** Ids dos favoritos, na ordem em que foram favoritados (cópia: alterar a lista não afeta o catálogo). */
    List<Long> ids();
}
