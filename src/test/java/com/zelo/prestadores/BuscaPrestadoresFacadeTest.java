package com.zelo.prestadores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.zelo.app.ContextoZelo;
import com.zelo.app.DadosDemonstracao;
import com.zelo.enums.CategoriaServico;
import com.zelo.enums.CriterioOrdenacao;
import com.zelo.model.PrestadorServico;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Busca de prestadores com os dados e resultados esperados da seção 3.3 (RF07 e RF08). */
class BuscaPrestadoresFacadeTest {

    private static final double LAT = DadosDemonstracao.PONTO_LATITUDE;
    private static final double LON = DadosDemonstracao.PONTO_LONGITUDE;

    private ContextoZelo ctx;

    @BeforeEach
    void preparar() {
        ctx = ContextoZelo.emMemoria(DadosDemonstracao.relogioDeReferencia());
        DadosDemonstracao.carregar(ctx);
    }

    private static List<String> nomes(List<ResultadoBusca> resultados) {
        return resultados.stream().map(r -> r.prestador().getNome()).toList();
    }

    @Test
    void buscarProximosOrdenaPorDistanciaComAsDistanciasEsperadas() {
        List<ResultadoBusca> r = ctx.busca().buscarProximos(LAT, LON, 30);

        assertEquals(List.of("Oficina do Jair", "Hidráulica Souza", "Eletro Lima", "Mecânica Central"), nomes(r));
        assertEquals(0.8, r.get(0).distanciaKm(), 0.05);
        assertEquals(2.0, r.get(1).distanciaKm(), 0.05);
        assertEquals(4.3, r.get(2).distanciaKm(), 0.05);
        assertEquals(27.9, r.get(3).distanciaKm(), 0.05);
    }

    @Test
    void raioPequenoExcluiOsMaisLongeEmUmaBuscaProxima() {
        assertEquals(List.of("Oficina do Jair"), nomes(ctx.busca().buscarProximos(LAT, LON, 1)));
        assertEquals(List.of("Oficina do Jair", "Hidráulica Souza"), nomes(ctx.busca().buscarProximos(LAT, LON, 3)));
    }

    @Test
    void mecanicoNoRaioDe10KmDaApenasOficinaDoJair() {
        FiltroBusca filtro = FiltroBusca.vazio().aPartirDe(LAT, LON)
            .comCategoria(CategoriaServico.MECANICO).comRaioKm(10.0);
        assertEquals(List.of("Oficina do Jair"), nomes(ctx.busca().buscar(filtro)));
    }

    @Test
    void mecanicoRaio30NotaMinima45PorDistanciaDaJairDepoisCentral() {
        FiltroBusca filtro = FiltroBusca.vazio().aPartirDe(LAT, LON)
            .comCategoria(CategoriaServico.MECANICO).comRaioKm(30.0).comNotaMinima(4.5)
            .ordenadoPor(CriterioOrdenacao.DISTANCIA);
        assertEquals(List.of("Oficina do Jair", "Mecânica Central"), nomes(ctx.busca().buscar(filtro)));
    }

    @Test
    void ordenarPorNotaColocaAMaiorNotaPrimeiro() {
        FiltroBusca filtro = FiltroBusca.vazio().aPartirDe(LAT, LON).comRaioKm(30.0)
            .ordenadoPor(CriterioOrdenacao.NOTA);
        assertEquals(List.of("Mecânica Central", "Oficina do Jair", "Hidráulica Souza", "Eletro Lima"),
            nomes(ctx.busca().buscar(filtro)));
    }

    @Test
    void filtroPorNomeIgnoraMaiusculasEAcentos() {
        assertEquals(List.of("Hidráulica Souza"), nomes(ctx.busca().buscar(FiltroBusca.vazio().comNome("hidraulica"))));
        assertEquals(List.of("Oficina do Jair"), nomes(ctx.busca().buscar(FiltroBusca.vazio().comNome("JAIR"))));
    }

    @Test
    void semFiltrosDevolveTodosPorNotaEDistanciaNula() {
        List<ResultadoBusca> r = ctx.busca().buscar(FiltroBusca.vazio());
        assertEquals(4, r.size());
        assertEquals("Mecânica Central", r.get(0).prestador().getNome());
        assertTrue(r.stream().allMatch(x -> x.distanciaKm() == null));
    }

    @Test
    void notaMinimaAltaPodeNaoEncontrarNinguem() {
        assertTrue(ctx.busca().buscar(FiltroBusca.vazio().comNotaMinima(5.0)).isEmpty());
    }

    @Test
    void prestadorSemLocalizacaoNaoEntraNaBuscaPorRaio() {
        ctx.prestadores().cadastrar(new PrestadorServico.Builder("Sem Mapa")
            .categoria(CategoriaServico.MECANICO).notaMedia(5.0).construir());

        assertEquals(4, ctx.busca().buscarProximos(LAT, LON, 100).size());
        assertEquals(5, ctx.busca().buscar(FiltroBusca.vazio()).size());
    }

    @Test
    void resultadoMostraContatoParaLigar() {
        ResultadoBusca jair = ctx.busca().buscarProximos(LAT, LON, 1).get(0);
        assertTrue(jair.contato().contains("tel:+55"));
        assertTrue(jair.contato().contains("https://wa.me/55"));
    }

    @Test
    void raioSemPontoOuOrdenarPorDistanciaSemPontoSaoRejeitados() {
        assertThrows(IllegalArgumentException.class,
            () -> ctx.busca().buscar(FiltroBusca.vazio().comRaioKm(10.0)));
        assertThrows(IllegalArgumentException.class,
            () -> ctx.busca().buscar(FiltroBusca.vazio().ordenadoPor(CriterioOrdenacao.DISTANCIA)));
    }

    @Test
    void filtrosInvalidosSaoRejeitados() {
        assertThrows(IllegalArgumentException.class, () -> FiltroBusca.vazio().comNotaMinima(6.0));
        assertThrows(IllegalArgumentException.class, () -> FiltroBusca.vazio().comRaioKm(-1.0));
        assertThrows(IllegalArgumentException.class, () -> FiltroBusca.vazio().aPartirDe(95, 0));
    }
}
