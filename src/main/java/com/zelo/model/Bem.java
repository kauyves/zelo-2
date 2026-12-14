package com.zelo.model;

/**
 * Qualquer coisa que precisa de manutenção (carro, casa, caixa d'água, ar-condicionado...).
 */

public abstract class Bem extends Entidade {

    private final String nome;

    protected Bem(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do bem é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getNome() {
        return nome;
    }

    /** Só bens com odômetro (carro) controlam quilometragem. */
    public boolean possuiQuilometragem() {
        return false;
    }

    /** Quilometragem atual, ou null se o bem não controla quilometragem. */
    public Double getQuilometragemAtual() {
        return null;
    }
}
