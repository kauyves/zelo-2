package com.zelo.service;

import com.zelo.CenarioTeste;
import com.zelo.enums.StatusManutencao;
import com.zelo.model.BemComum;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PainelPendenciasTest {

    private final CenarioTeste c = new CenarioTeste();

    @Test
    void ordenaPorUrgenciaVencidaProximaEmDia() {
        BemComum casa = c.bens.cadastrarBemComum("Casa", "Rua X");
        LocalDate h = CenarioTeste.HOJE;
        // intervalo de 1 mês: data base = vencimento desejado - 1 mês
        c.tarefas.cadastrarPorTempo(casa.getId(), "em dia (60 dias)", 1, h.plusDays(60).minusMonths(1));
        c.tarefas.cadastrarPorTempo(casa.getId(), "próxima (10 dias)", 1, h.plusDays(10).minusMonths(1));
        c.tarefas.cadastrarPorTempo(casa.getId(), "vencida há 2 dias", 1, h.minusDays(2).minusMonths(1));
        c.tarefas.cadastrarPorTempo(casa.getId(), "vencida há 20 dias", 1, h.minusDays(20).minusMonths(1));
        c.tarefas.cadastrarPorTempo(casa.getId(), "próxima (3 dias)", 1, h.plusDays(3).minusMonths(1));

        List<ItemPendencia> itens = c.painel.listar();

        assertEquals(List.of("vencida há 20 dias", "vencida há 2 dias", "próxima (3 dias)",
                "próxima (10 dias)", "em dia (60 dias)"),
            itens.stream().map(i -> i.getTarefa().getDescricao()).toList());
        assertEquals(StatusManutencao.VENCIDA, itens.get(0).getStatus());
        assertEquals(StatusManutencao.EM_DIA, itens.get(4).getStatus());
    }

    @Test
    void listarUrgentesNaoTrazEmDia() {
        BemComum casa = c.bens.cadastrarBemComum("Casa", "Rua X");
        c.tarefas.cadastrarPorTempo(casa.getId(), "em dia", 6);
        c.tarefas.cadastrarPorTempo(casa.getId(), "vencida", 1, CenarioTeste.HOJE.minusMonths(3));

        assertEquals(1, c.painel.listarUrgentes().size());
    }

    @Test
    void formatarMostraStatusEVencimento() {
        var carro = c.bens.cadastrarCarro("Gol", "ABC1D23", 45_000);
        c.tarefas.cadastrarPorQuilometragem(carro.getId(), "Óleo", 10_000);
        c.bens.atualizarQuilometragem(carro.getId(), 55_300);

        String texto = c.painel.formatar();
        assertTrue(texto.contains("[VENCIDA]"));
        assertTrue(texto.contains("passou 300 km do limite de 55.000 km"));
    }
}
