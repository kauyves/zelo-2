package com.zelo.service;

import com.zelo.CenarioTeste;
import com.zelo.enums.StatusManutencao;
import com.zelo.model.BemComum;
import com.zelo.model.Carro;
import com.zelo.model.Manutencao;
import com.zelo.model.PrestadorServico;
import com.zelo.model.TarefaManutencao;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ManutencaoServiceTest {

    private final CenarioTeste c = new CenarioTeste();

    @Test
    void registrarRecalculaVencimentoEAtualizaOdometro() {
        Carro gol = c.bens.cadastrarCarro("Gol", "ABC1D23", 45_000);
        TarefaManutencao oleo = c.tarefas.cadastrarPorAmbos(gol.getId(), "Óleo", 6, 10_000,
            CenarioTeste.HOJE.minusMonths(7)); // vencida por data
        assertEquals(StatusManutencao.VENCIDA, oleo.avaliar(CenarioTeste.HOJE));

        PrestadorServico oficina = c.prestadores.cadastrar("Oficina", "1", "Mecânica", "Rua A");
        Manutencao m = c.manutencoes.registrar(oleo.getId(), CenarioTeste.HOJE, 47_000.0, 250.0,
            oficina.getId(), "sintético");

        assertEquals(CenarioTeste.HOJE.plusMonths(6), oleo.getProximaData());
        assertEquals(57_000.0, oleo.getProximaQuilometragem());
        assertEquals(47_000.0, gol.getQuilometragemAtual());
        assertEquals(StatusManutencao.EM_DIA, oleo.avaliar(CenarioTeste.HOJE));
        assertEquals(oficina, m.getPrestador());
        assertEquals(1, c.manutencoes.historico(oleo.getId()).size());
    }

    @Test
    void bemSemQuilometragemIgnoraKmERecalculaPorTempo() {
        BemComum caixa = c.bens.cadastrarBemComum("Caixa d'água", "Telhado");
        TarefaManutencao limpeza = c.tarefas.cadastrarPorTempo(caixa.getId(), "Limpeza", 6,
            CenarioTeste.HOJE.minusMonths(8));

        Manutencao m = c.manutencoes.registrar(limpeza.getId(), CenarioTeste.HOJE, 999.0, 120.0, null, null);

        assertNull(m.getQuilometragem());
        assertEquals(CenarioTeste.HOJE.plusMonths(6), limpeza.getProximaData());
    }

    @Test
    void carroExigeQuilometragemEKmNaoPodeDiminuir() {
        Carro gol = c.bens.cadastrarCarro("Gol", "ABC1D23", 45_000);
        TarefaManutencao t = c.tarefas.cadastrarPorTempo(gol.getId(), "Filtro", 12);

        assertThrows(IllegalArgumentException.class,
            () -> c.manutencoes.registrar(t.getId(), CenarioTeste.HOJE, null, 10, null, null));
        assertThrows(IllegalArgumentException.class,
            () -> c.manutencoes.registrar(t.getId(), CenarioTeste.HOJE, 44_000.0, 10, null, null));
        // nada foi alterado pelas tentativas inválidas
        assertEquals(45_000.0, gol.getQuilometragemAtual());
        assertEquals(0, c.manutencoes.historico(t.getId()).size());
    }

    @Test
    void rejeitaDataFuturaECustoNegativo() {
        BemComum ar = c.bens.cadastrarBemComum("Ar", "Sala");
        TarefaManutencao t = c.tarefas.cadastrarPorTempo(ar.getId(), "Filtros", 3);

        assertThrows(IllegalArgumentException.class,
            () -> c.manutencoes.registrar(t.getId(), LocalDate.of(2027, 1, 1), null, 10, null, null));
        assertThrows(IllegalArgumentException.class,
            () -> c.manutencoes.registrar(t.getId(), CenarioTeste.HOJE, null, -5, null, null));
    }

    @Test
    void historicoVemDoMaisRecenteParaOMaisAntigo() {
        BemComum ar = c.bens.cadastrarBemComum("Ar", "Sala");
        TarefaManutencao t = c.tarefas.cadastrarPorTempo(ar.getId(), "Filtros", 3);
        c.manutencoes.registrar(t.getId(), LocalDate.of(2026, 3, 1), null, 10, null, null);
        c.manutencoes.registrar(t.getId(), LocalDate.of(2026, 9, 1), null, 10, null, null);

        var historico = c.manutencoes.historico(t.getId());
        assertEquals(LocalDate.of(2026, 9, 1), historico.get(0).getData());
        assertEquals(LocalDate.of(2026, 3, 1), historico.get(1).getData());
    }

    @Test
    void placaDuplicadaEhRejeitada() {
        c.bens.cadastrarCarro("Gol", "ABC1D23", 1);
        assertThrows(IllegalArgumentException.class, () -> c.bens.cadastrarCarro("Outro", "abc1d23", 1));
    }
}
