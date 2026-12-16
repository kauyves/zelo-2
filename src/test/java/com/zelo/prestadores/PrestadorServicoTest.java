package com.zelo.prestadores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.zelo.enums.CategoriaServico;
import com.zelo.model.PrestadorServico;
import org.junit.jupiter.api.Test;

class PrestadorServicoTest {

    @Test
    void builderMontaPrestadorCompleto() {
        PrestadorServico p = new PrestadorServico.Builder("  Oficina do Jair ")
            .categoria(CategoriaServico.MECANICO).telefone("(88) 90000-0001").notaMedia(4.8)
            .localizacao(-5.9938, -40.2960).endereco("Rua A, 1").construir();

        assertEquals("Oficina do Jair", p.getNome());
        assertEquals(CategoriaServico.MECANICO, p.getCategoria());
        assertEquals(4.8, p.getNotaMedia());
        assertTrue(p.possuiLocalizacao());
        assertEquals("tel:+5588900000001", p.linkTelefone().orElseThrow());
        assertEquals("https://wa.me/5588900000001", p.linkWhatsApp().orElseThrow());
    }

    @Test
    void soONomeEObrigatorio() {
        PrestadorServico p = new PrestadorServico.Builder("Só Nome").construir();
        assertEquals(CategoriaServico.OUTRO, p.getCategoria());
        assertEquals(0.0, p.getNotaMedia());
        assertFalse(p.possuiLocalizacao());
        assertTrue(p.linkTelefone().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new PrestadorServico.Builder("  ").construir());
        assertThrows(IllegalArgumentException.class, () -> new PrestadorServico.Builder(null).construir());
    }

    @Test
    void rejeitaNotaECoordenadasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> new PrestadorServico.Builder("X").notaMedia(5.1).construir());
        assertThrows(IllegalArgumentException.class, () -> new PrestadorServico.Builder("X").notaMedia(-0.1).construir());
        assertThrows(IllegalArgumentException.class,
            () -> new PrestadorServico.Builder("X").localizacao(100, 0).construir());
    }

    @Test
    void construtorAntigoContinuaFuncionando() {
        PrestadorServico p = new PrestadorServico("Oficina", "1", "Mecânica", "Rua A");
        assertEquals(CategoriaServico.OUTRO, p.getCategoria());
        assertEquals("Mecânica", p.getDescricaoServico());
    }

    @Test
    void categoriaInterpretaTextoComOuSemAcento() {
        assertEquals(CategoriaServico.MECANICO, CategoriaServico.interpretar("mecânico"));
        assertEquals(CategoriaServico.ENCANADOR, CategoriaServico.interpretar(" ENCANADOR "));
        assertThrows(IllegalArgumentException.class, () -> CategoriaServico.interpretar("padeiro"));
        assertThrows(IllegalArgumentException.class, () -> CategoriaServico.interpretar(" "));
    }
}
