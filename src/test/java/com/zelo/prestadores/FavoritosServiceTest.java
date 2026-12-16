package com.zelo.prestadores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.zelo.app.ContextoZelo;
import com.zelo.app.DadosDemonstracao;
import com.zelo.exception.PrestadorNaoEncontradoException;
import com.zelo.model.PrestadorServico;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RF09: favoritar, desfavoritar, listar e desfazer a última ação (padrão Command). */
class FavoritosServiceTest {

    private FavoritosService favoritos;

    @BeforeEach
    void preparar() {
        ContextoZelo ctx = ContextoZelo.emMemoria(DadosDemonstracao.relogioDeReferencia());
        DadosDemonstracao.carregar(ctx);
        favoritos = ctx.favoritos();
    }

    private List<String> nomesDosFavoritos() {
        return favoritos.listar().stream().map(PrestadorServico::getNome).toList();
    }

    @Test
    void roteiroDoEnunciadoFavoritarListarDesfazerListar() {
        assertTrue(favoritos.favoritar(1)); // Oficina do Jair

        assertEquals(List.of("Oficina do Jair"), nomesDosFavoritos());

        assertTrue(favoritos.desfazerUltima());

        assertTrue(favoritos.listar().isEmpty());
    }

    @Test
    void desfazerVoltaUmaAcaoPorVezNaOrdemInversa() {
        favoritos.favoritar(1);
        favoritos.favoritar(2);
        favoritos.desfavoritar(1);
        assertEquals(List.of("Hidráulica Souza"), nomesDosFavoritos());

        favoritos.desfazerUltima(); // desfaz o desfavoritar
        assertTrue(favoritos.ehFavorito(1));
        assertTrue(favoritos.ehFavorito(2));

        favoritos.desfazerUltima(); // desfaz favoritar do 2
        assertEquals(List.of("Oficina do Jair"), nomesDosFavoritos());

        favoritos.desfazerUltima(); // desfaz favoritar do 1
        assertTrue(favoritos.listar().isEmpty());
        assertFalse(favoritos.haAcaoParaDesfazer());
    }

    @Test
    void desfazerSemHistoricoNaoFazNadaEDevolveFalse() {
        assertFalse(favoritos.desfazerUltima());
    }

    @Test
    void favoritarDeNovoNaoMudaNadaENaoEntraNoHistorico() {
        assertTrue(favoritos.favoritar(1));
        assertFalse(favoritos.favoritar(1));

        assertTrue(favoritos.desfazerUltima());
        assertFalse(favoritos.desfazerUltima());
        assertTrue(favoritos.listar().isEmpty());
    }

    @Test
    void desfavoritarQuemNaoEraFavoritoNaoMudaNada() {
        assertFalse(favoritos.desfavoritar(3));
        assertFalse(favoritos.haAcaoParaDesfazer());
    }

    @Test
    void idInexistenteLancaExcecaoPropria() {
        assertThrows(PrestadorNaoEncontradoException.class, () -> favoritos.favoritar(999));
        assertThrows(PrestadorNaoEncontradoException.class, () -> favoritos.desfavoritar(999));
    }

    @Test
    void listaDevolvidaEhCopia() {
        favoritos.favoritar(1);
        List<PrestadorServico> lista = favoritos.listar();
        lista.clear();
        assertEquals(1, favoritos.listar().size());
    }
}
