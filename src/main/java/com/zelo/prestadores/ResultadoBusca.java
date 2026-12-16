package com.zelo.prestadores;

import com.zelo.model.PrestadorServico;

import java.util.Locale;

/** Um prestador encontrado, com a distância até o ponto de busca (null se não houve ponto) e o contato. */
public record ResultadoBusca(PrestadorServico prestador, Double distanciaKm) {

    /** Texto de contato para ligar: telefone + link tel: e WhatsApp. */
    public String contato() {
        if (prestador.linkTelefone().isEmpty()) {
            return "sem telefone cadastrado";
        }
        return prestador.getTelefone() + " | " + prestador.linkTelefone().get()
            + " | " + prestador.linkWhatsApp().orElse("");
    }

    /** Linha pronta para o console. */
    public String formatar() {
        String distancia = distanciaKm == null ? "" : String.format(Locale.forLanguageTag("pt-BR"), " | %.1f km", distanciaKm);
        return String.format(Locale.forLanguageTag("pt-BR"), "%s (%s) | nota %.1f%s",
            prestador.getNome(), prestador.getCategoria().getRotulo(), prestador.getNotaMedia(), distancia);
    }
}
