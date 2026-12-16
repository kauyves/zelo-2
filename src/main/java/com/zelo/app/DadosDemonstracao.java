package com.zelo.app;

import com.zelo.enums.CategoriaServico;
import com.zelo.model.BemComum;
import com.zelo.model.Carro;
import com.zelo.model.PrestadorServico;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Dados da seção 3.3 do enunciado (data de referência 12/11/2026).
 *
 * As coordenadas e telefones dos prestadores são FICTÍCIOS: foram escolhidos para que as distâncias
 * até o ponto de busca (-6,0010; -40,2960) deem as esperadas (0,8 / 2,0 / 4,3 / 27,9 km).
 */
public final class DadosDemonstracao {

    public static final LocalDate DATA_REFERENCIA = LocalDate.of(2026, 11, 12);
    public static final double PONTO_LATITUDE = -6.0010;
    public static final double PONTO_LONGITUDE = -40.2960;

    private DadosDemonstracao() {
    }

    /** Relógio parado na data de referência, para o painel sempre dar o resultado esperado. */
    public static Clock relogioDeReferencia() {
        ZoneId zona = ZoneId.of("America/Fortaleza");
        return Clock.fixed(DATA_REFERENCIA.atTime(9, 0).atZone(zona).toInstant(), zona);
    }

    public static void carregar(ContextoZelo ctx) {
        // Carro: última troca de óleo com 40.000 km em 10/03/2026; hoje está com 48.900 km.
        Carro carro = ctx.bens().cadastrarCarro("Carro", "HAA-1234", 40_000);
        ctx.tarefas().cadastrarPorAmbos(carro.getId(), "Troca de óleo", 6, 10_000, LocalDate.of(2026, 3, 10));
        ctx.bens().atualizarQuilometragem(carro.getId(), 48_900);

        BemComum caixa = ctx.bens().cadastrarBemComum("Caixa d'água", "Casa");
        ctx.tarefas().cadastrarPorTempo(caixa.getId(), "Limpeza", 6, LocalDate.of(2026, 5, 15));

        BemComum ar = ctx.bens().cadastrarBemComum("Ar-condicionado", "Sala");
        ctx.tarefas().cadastrarPorTempo(ar.getId(), "Filtro", 3, LocalDate.of(2026, 9, 20));

        ctx.prestadores().cadastrar(new PrestadorServico.Builder("Oficina do Jair")
            .categoria(CategoriaServico.MECANICO).notaMedia(4.8).telefone("(88) 90000-0001")
            .localizacao(-5.9938, -40.2960).construir());
        ctx.prestadores().cadastrar(new PrestadorServico.Builder("Hidráulica Souza")
            .categoria(CategoriaServico.ENCANADOR).notaMedia(4.5).telefone("(88) 90000-0002")
            .localizacao(-6.0010, -40.2779).construir());
        ctx.prestadores().cadastrar(new PrestadorServico.Builder("Eletro Lima")
            .categoria(CategoriaServico.ELETRICISTA).notaMedia(4.2).telefone("(88) 90000-0003")
            .localizacao(-6.0397, -40.2960).construir());
        ctx.prestadores().cadastrar(new PrestadorServico.Builder("Mecânica Central")
            .categoria(CategoriaServico.MECANICO).notaMedia(4.9).telefone("(88) 90000-0004")
            .localizacao(-6.0010, -40.0437).construir());
    }
}
