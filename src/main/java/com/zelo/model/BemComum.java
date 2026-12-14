package com.zelo.model;

/** Bem sem quilometragem: caixa d'água, ar-condicionado, casa etc. Tem nome e local. */

public class BemComum extends Bem {

    private final String local;

    public BemComum(String nome, String local) {
        super(nome);
        if (local == null || local.isBlank()) {
            throw new IllegalArgumentException("O local do bem é obrigatório.");
        }
        this.local = local.trim();
    }

    public String getLocal() {
        return local;
    }

    @Override
    public String toString() {
        return getNome() + " (" + local + ")";
    }
}
