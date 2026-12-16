package com.zelo.prestadores;

import com.zelo.enums.CriterioOrdenacao;
import com.zelo.model.PrestadorServico;
import com.zelo.service.PrestadorService;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Padrão: Facade (estrutural)
 *
 * Esconde atrás de UMA chamada tudo o que localizar + filtrar + ordenar prestadores exige:
 * ler o cadastro, calcular a distância (Haversine), aplicar nome/categoria/nota/raio e ordenar.
 * Quem usa (menu, testes) só conhece {@link #buscar(FiltroBusca)}.
 */
// Padrão: Facade
public class BuscaPrestadoresFacade {

    private final PrestadorService prestadores;

    public BuscaPrestadoresFacade(PrestadorService prestadores) {
        this.prestadores = prestadores;
    }

    /** RF07: prestadores dentro de um raio (km) de um ponto, do mais perto para o mais longe. */
    public List<ResultadoBusca> buscarProximos(double latitude, double longitude, double raioKm) {
        return buscar(FiltroBusca.vazio()
            .aPartirDe(latitude, longitude)
            .comRaioKm(raioKm)
            .ordenadoPor(CriterioOrdenacao.DISTANCIA));
    }

    /** RF08: busca com filtros combinados (todos os filtros informados precisam ser atendidos). */
    public List<ResultadoBusca> buscar(FiltroBusca filtro) {
        if ((filtro.latitude() == null) != (filtro.longitude() == null)) {
            throw new IllegalArgumentException("Informe latitude e longitude do ponto de busca.");
        }
        if (filtro.raioKm() != null && !filtro.temPonto()) {
            throw new IllegalArgumentException("Para filtrar por raio, informe o ponto de busca (latitude e longitude).");
        }
        if (filtro.ordenacao() == CriterioOrdenacao.DISTANCIA && !filtro.temPonto()) {
            throw new IllegalArgumentException("Para ordenar por distância, informe o ponto de busca.");
        }

        List<ResultadoBusca> resultados = new ArrayList<>();
        for (PrestadorServico p : prestadores.listar()) {
            if (!atendeNomeCategoriaNota(p, filtro)) {
                continue;
            }
            Double distancia = calcularDistancia(p, filtro);
            if (filtro.raioKm() != null && (distancia == null || distancia > filtro.raioKm())) {
                continue; // sem localização ou fora do raio
            }
            resultados.add(new ResultadoBusca(p, distancia));
        }
        resultados.sort(comparadorPara(filtro));
        return List.copyOf(resultados);
    }

    private boolean atendeNomeCategoriaNota(PrestadorServico p, FiltroBusca filtro) {
        if (filtro.nome() != null && !semAcento(p.getNome()).contains(semAcento(filtro.nome()))) {
            return false;
        }
        if (filtro.categoria() != null && p.getCategoria() != filtro.categoria()) {
            return false;
        }
        return filtro.notaMinima() == null || p.getNotaMedia() >= filtro.notaMinima();
    }

    private Double calcularDistancia(PrestadorServico p, FiltroBusca filtro) {
        if (!filtro.temPonto() || !p.possuiLocalizacao()) {
            return null;
        }
        return Haversine.distanciaKm(filtro.latitude(), filtro.longitude(), p.getLatitude(), p.getLongitude());
    }

    private Comparator<ResultadoBusca> comparadorPara(FiltroBusca filtro) {
        Comparator<ResultadoBusca> porDistancia =
            Comparator.comparing(ResultadoBusca::distanciaKm, Comparator.nullsLast(Comparator.naturalOrder()));
        Comparator<ResultadoBusca> porNota =
            Comparator.comparingDouble((ResultadoBusca r) -> r.prestador().getNotaMedia()).reversed();
        Comparator<ResultadoBusca> porNome = Comparator.comparing(r -> r.prestador().getNome());

        // Sem critério explícito: com ponto de busca ordena por distância; sem ponto, por nota.
        CriterioOrdenacao criterio = filtro.ordenacao() != null ? filtro.ordenacao()
            : (filtro.temPonto() ? CriterioOrdenacao.DISTANCIA : CriterioOrdenacao.NOTA);
        return criterio == CriterioOrdenacao.DISTANCIA
            ? porDistancia.thenComparing(porNota).thenComparing(porNome)
            : porNota.thenComparing(porDistancia).thenComparing(porNome);
    }

    private static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT);
    }
}
