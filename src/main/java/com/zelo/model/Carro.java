package com.zelo.model;

import java.util.regex.Pattern;

// Bem com placa e quilometragem atual.
public class Carro extends Bem {

    // Aceita placa antiga (ABC1234) e Mercosul (ABC1D23)
    private static final Pattern PADRAO_PLACA = Pattern.compile("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$");

    private final String placa;
    private double quilometragemAtual;

    public Carro(String nome, String placa, double quilometragemAtual) {
        super(nome);
        this.placa = normalizarPlaca(placa);
        if (quilometragemAtual < 0) {
            throw new IllegalArgumentException("A quilometragem não pode ser negativa.");
        }
        this.quilometragemAtual = quilometragemAtual;
    }

    private static String normalizarPlaca(String placa) {
        if (placa == null) {
            throw new IllegalArgumentException("A placa é obrigatória.");
        }
        String normalizada = placa.trim().toUpperCase().replace("-", "");
        if (!PADRAO_PLACA.matcher(normalizada).matches()) {
            throw new IllegalArgumentException("Placa inválida: " + placa);
        }
        return normalizada;
    }

    public String getPlaca() {
        return placa;
    }

    @Override
    public boolean possuiQuilometragem() {
        return true;
    }

    @Override
    public Double getQuilometragemAtual() {
        return quilometragemAtual;
    }

    // O odômetro nunca volta: rejeita valor menor que o atual (evita erro de digitação).

    public void atualizarQuilometragem(double novaQuilometragem) {
        if (novaQuilometragem < quilometragemAtual) {
            throw new IllegalArgumentException(
                "Quilometragem informada (" + novaQuilometragem
                    + ") é menor que a atual (" + quilometragemAtual + ").");
        }
        this.quilometragemAtual = novaQuilometragem;
    }

    @Override
    public String toString() {
        return getNome() + " (placa " + placa + ")";
    }
}
