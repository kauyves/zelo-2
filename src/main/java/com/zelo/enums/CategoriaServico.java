package com.zelo.enums;

import java.text.Normalizer;

/** Categoria de um prestador de serviço (RF06). Conjunto fixo, por isso é um enum. */
public enum CategoriaServico {
    MECANICO("Mecânico"),
    ENCANADOR("Encanador"),
    ELETRICISTA("Eletricista"),
    DIARISTA("Diarista"),
    DEDETIZADOR("Dedetizador"),
    OUTRO("Outro");

    private final String rotulo;

    CategoriaServico(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    /** Converte texto digitado ("mecanico", "Mecânico", "ENCANADOR") na categoria correspondente. */
    public static CategoriaServico interpretar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("A categoria é obrigatória.");
        }
        String limpo = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toUpperCase();
        for (CategoriaServico categoria : values()) {
            if (categoria.name().equals(limpo)) {
                return categoria;
            }
        }
        throw new IllegalArgumentException("Categoria desconhecida: " + texto);
    }
}
