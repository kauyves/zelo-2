package com.zelo.prestadores;

import com.zelo.enums.CategoriaServico;
import com.zelo.enums.CriterioOrdenacao;

/**
 * Filtros combináveis da busca de prestadores (RF08). Todos são opcionais (null = não filtra).
 * O objeto é imutável: cada "com..." devolve uma cópia com o filtro a mais.
 *
 * O ponto de referência (latitude/longitude) é necessário para filtrar por raio
 * ou ordenar por distância; isso é validado em {@link BuscaPrestadoresFacade#buscar}.
 */
public record FiltroBusca(String nome, CategoriaServico categoria, Double notaMinima, Double raioKm,
                          Double latitude, Double longitude, CriterioOrdenacao ordenacao) {

    public FiltroBusca {
        if (notaMinima != null && (notaMinima < 0 || notaMinima > 5)) {
            throw new IllegalArgumentException("A nota mínima deve estar entre 0 e 5.");
        }
        if (raioKm != null && raioKm <= 0) {
            throw new IllegalArgumentException("O raio deve ser maior que zero.");
        }
        if (latitude != null && (latitude < -90 || latitude > 90)
            || longitude != null && (longitude < -180 || longitude > 180)) {
            throw new IllegalArgumentException("Coordenadas inválidas.");
        }
        if (nome != null && nome.isBlank()) {
            nome = null;
        }
    }

    public static FiltroBusca vazio() {
        return new FiltroBusca(null, null, null, null, null, null, null);
    }

    public FiltroBusca comNome(String nome) {
        return new FiltroBusca(nome, categoria, notaMinima, raioKm, latitude, longitude, ordenacao);
    }

    public FiltroBusca comCategoria(CategoriaServico categoria) {
        return new FiltroBusca(nome, categoria, notaMinima, raioKm, latitude, longitude, ordenacao);
    }

    public FiltroBusca comNotaMinima(Double notaMinima) {
        return new FiltroBusca(nome, categoria, notaMinima, raioKm, latitude, longitude, ordenacao);
    }

    public FiltroBusca comRaioKm(Double raioKm) {
        return new FiltroBusca(nome, categoria, notaMinima, raioKm, latitude, longitude, ordenacao);
    }

    public FiltroBusca aPartirDe(double latitude, double longitude) {
        return new FiltroBusca(nome, categoria, notaMinima, raioKm, latitude, longitude, ordenacao);
    }

    public FiltroBusca ordenadoPor(CriterioOrdenacao ordenacao) {
        return new FiltroBusca(nome, categoria, notaMinima, raioKm, latitude, longitude, ordenacao);
    }

    boolean temPonto() {
        return latitude != null && longitude != null;
    }
}
