package com.zelo.prestadores;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Favoritos guardados só em memória (somem ao fechar o programa). */
public class FavoritosEmMemoria implements CatalogoFavoritos {

    private final Set<Long> ids = new LinkedHashSet<>();

    @Override
    public boolean adicionar(long prestadorId) {
        return ids.add(prestadorId);
    }

    @Override
    public boolean remover(long prestadorId) {
        return ids.remove(prestadorId);
    }

    @Override
    public List<Long> ids() {
        return new ArrayList<>(ids);
    }
}
