package com.zelo.model;

// Profissional ou empresa que realiza manutenções.
// Latitude/longitude ficam opcionais; serão usadas na busca por localização (próxima etapa).
public class PrestadorServico extends Entidade {

    private final String nome;
    private final String telefone;
    private final String descricaoServico;
    private final String endereco;
    private Double latitude;
    private Double longitude;

    public PrestadorServico(String nome, String telefone, String descricaoServico, String endereco) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do prestador é obrigatório.");
        }
        this.nome = nome.trim();
        this.telefone = telefone;
        this.descricaoServico = descricaoServico;
        this.endereco = endereco;
    }

    public void definirLocalizacao(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Coordenadas inválidas.");
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getDescricaoServico() {
        return descricaoServico;
    }

    public String getEndereco() {
        return endereco;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return nome;
    }
}
