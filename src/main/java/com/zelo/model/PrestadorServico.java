package com.zelo.model;

import com.zelo.enums.CategoriaServico;

import java.util.Optional;

/**
 * Profissional ou empresa que realiza manutenções (RF06).
 * Tem nome, categoria, telefone, localização (latitude/longitude) e nota média.
 *
 * Como são muitos campos opcionais, a criação "completa" é feita pelo {@link Builder}.
 * O construtor simples de 4 parâmetros continua existindo (categoria OUTRO, sem nota).
 */
public class PrestadorServico extends Entidade {

    public static final double NOTA_MAXIMA = 5.0;

    private final String nome;
    private final CategoriaServico categoria;
    private final String telefone;
    private final String descricaoServico;
    private final String endereco;
    private Double latitude;
    private Double longitude;
    private double notaMedia;

    public PrestadorServico(String nome, String telefone, String descricaoServico, String endereco) {
        this(new Builder(nome).telefone(telefone).descricaoServico(descricaoServico).endereco(endereco));
    }

    private PrestadorServico(Builder b) {
        if (b.nome == null || b.nome.isBlank()) {
            throw new IllegalArgumentException("O nome do prestador é obrigatório.");
        }
        this.nome = b.nome.trim();
        this.categoria = b.categoria;
        this.telefone = b.telefone;
        this.descricaoServico = b.descricaoServico;
        this.endereco = b.endereco;
        this.notaMedia = validarNota(b.notaMedia);
        if (b.latitude != null) {
            definirLocalizacao(b.latitude, b.longitude);
        }
    }

    public void definirLocalizacao(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Coordenadas inválidas.");
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public void definirNotaMedia(double notaMedia) {
        this.notaMedia = validarNota(notaMedia);
    }

    private static double validarNota(double nota) {
        if (Double.isNaN(nota) || nota < 0 || nota > NOTA_MAXIMA) {
            throw new IllegalArgumentException("A nota média deve estar entre 0 e " + (int) NOTA_MAXIMA + ".");
        }
        return nota;
    }

    public boolean possuiLocalizacao() {
        return latitude != null && longitude != null;
    }

    // ---------- Contato (RF07) ----------

    /** Link para ligar, ex.: "tel:+5588999990001". Vazio se não há telefone. */
    public Optional<String> linkTelefone() {
        return numeroInternacional().map(n -> "tel:+" + n);
    }

    /** Link do WhatsApp, ex.: "https://wa.me/5588999990001". Vazio se não há telefone. */
    public Optional<String> linkWhatsApp() {
        return numeroInternacional().map(n -> "https://wa.me/" + n);
    }

    // Só dígitos, com o código do Brasil (55) na frente quando faltar.
    private Optional<String> numeroInternacional() {
        if (telefone == null) {
            return Optional.empty();
        }
        String digitos = telefone.replaceAll("\\D", "");
        if (digitos.length() < 8) {
            return Optional.empty();
        }
        return Optional.of(digitos.length() <= 11 ? "55" + digitos : digitos);
    }

    // ---------- Getters ----------

    public String getNome() {
        return nome;
    }

    public CategoriaServico getCategoria() {
        return categoria;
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

    public double getNotaMedia() {
        return notaMedia;
    }

    @Override
    public String toString() {
        return nome;
    }

    // Padrão: Builder (criação)
    // Monta um PrestadorServico passo a passo: só o nome é obrigatório, o resto é opcional.
    public static class Builder {

        private final String nome;
        private CategoriaServico categoria = CategoriaServico.OUTRO;
        private String telefone;
        private String descricaoServico;
        private String endereco;
        private Double latitude;
        private Double longitude;
        private double notaMedia;

        public Builder(String nome) {
            this.nome = nome;
        }

        public Builder categoria(CategoriaServico categoria) {
            if (categoria == null) {
                throw new IllegalArgumentException("A categoria é obrigatória.");
            }
            this.categoria = categoria;
            return this;
        }

        public Builder telefone(String telefone) {
            this.telefone = telefone;
            return this;
        }

        public Builder descricaoServico(String descricaoServico) {
            this.descricaoServico = descricaoServico;
            return this;
        }

        public Builder endereco(String endereco) {
            this.endereco = endereco;
            return this;
        }

        public Builder localizacao(double latitude, double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
            return this;
        }

        public Builder notaMedia(double notaMedia) {
            this.notaMedia = notaMedia;
            return this;
        }

        public PrestadorServico construir() {
            return new PrestadorServico(this);
        }
    }
}
