package com.zelo.model;

import com.zelo.enums.StatusManutencao;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TarefaManutencaoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 14);

    private Carro carro(double km) {
        return new Carro("Gol", "ABC1D23", km);
    }

    @Test
    void porTempoCalculaProximaData() {
        BemComum caixa = new BemComum("Caixa d'água", "Telhado");
        TarefaManutencao t = TarefaManutencao.porTempo(caixa, "Limpeza", 6, LocalDate.of(2026, 6, 14));
        assertEquals(LocalDate.of(2026, 12, 14), t.getProximaData());
    }

    @Test
    void porTempoRespeitaLimitesDe30Dias() {
        BemComum caixa = new BemComum("Caixa d'água", "Telhado");
        // vence em N dias => data base = hoje + N dias - 1 mês (intervalo de 1 mês)
        assertEquals(StatusManutencao.EM_DIA, statusTempo(caixa, 31));
        assertEquals(StatusManutencao.PROXIMA, statusTempo(caixa, 30));
        assertEquals(StatusManutencao.PROXIMA, statusTempo(caixa, 0));
        assertEquals(StatusManutencao.VENCIDA, statusTempo(caixa, -1));
    }

    private StatusManutencao statusTempo(Bem bem, int diasParaVencer) {
        LocalDate vencimento = HOJE.plusDays(diasParaVencer);
        TarefaManutencao t = TarefaManutencao.porTempo(bem, "X", 1, vencimento.minusMonths(1));
        assertEquals(vencimento, t.getProximaData());
        return t.avaliar(HOJE);
    }

    @Test
    void porQuilometragemRespeitaLimiteDe500Km() {
        Carro carro = carro(45_000);
        TarefaManutencao t = TarefaManutencao.porQuilometragem(carro, "Óleo", 10_000);
        assertEquals(55_000.0, t.getProximaQuilometragem());
        assertEquals(StatusManutencao.EM_DIA, t.avaliar(HOJE));

        carro.atualizarQuilometragem(54_499);   // faltam 501
        assertEquals(StatusManutencao.EM_DIA, t.avaliar(HOJE));
        carro.atualizarQuilometragem(54_500);   // faltam 500
        assertEquals(StatusManutencao.PROXIMA, t.avaliar(HOJE));
        carro.atualizarQuilometragem(55_000);   // faltam 0
        assertEquals(StatusManutencao.PROXIMA, t.avaliar(HOJE));
        carro.atualizarQuilometragem(55_001);   // passou
        assertEquals(StatusManutencao.VENCIDA, t.avaliar(HOJE));
    }

    @Test
    void ambosVenceOQuePrimeiroOcorrer() {
        // Data em dia (vence em ~6 meses), mas km estoura => VENCIDA
        Carro c1 = carro(45_000);
        TarefaManutencao t1 = TarefaManutencao.porAmbos(c1, "Óleo", 6, 10_000, HOJE);
        c1.atualizarQuilometragem(56_000);
        assertEquals(StatusManutencao.VENCIDA, t1.avaliar(HOJE));

        // Km em dia, mas data estourou => VENCIDA
        Carro c2 = carro(45_000);
        TarefaManutencao t2 = TarefaManutencao.porAmbos(c2, "Óleo", 6, 10_000, HOJE.minusMonths(7));
        assertEquals(StatusManutencao.VENCIDA, t2.avaliar(HOJE));

        // Tudo em dia
        Carro c3 = carro(45_000);
        TarefaManutencao t3 = TarefaManutencao.porAmbos(c3, "Óleo", 6, 10_000, HOJE);
        assertEquals(StatusManutencao.EM_DIA, t3.avaliar(HOJE));
    }

    @Test
    void quilometragemEmBemSemOdometroEhRejeitada() {
        BemComum ar = new BemComum("Ar-condicionado", "Sala");
        assertThrows(IllegalArgumentException.class,
            () -> TarefaManutencao.porQuilometragem(ar, "Limpeza", 1000));
        assertThrows(IllegalArgumentException.class,
            () -> TarefaManutencao.porAmbos(ar, "Limpeza", 3, 1000, HOJE));
    }

    @Test
    void intervalosInvalidosSaoRejeitados() {
        Carro carro = carro(0);
        assertThrows(IllegalArgumentException.class, () -> TarefaManutencao.porTempo(carro, "X", 0, HOJE));
        assertThrows(IllegalArgumentException.class, () -> TarefaManutencao.porQuilometragem(carro, "X", 0));
        assertThrows(IllegalArgumentException.class, () -> TarefaManutencao.porTempo(carro, " ", 6, HOJE));
    }

    @Test
    void carroValidaPlacaEQuilometragem() {
        assertEquals("ABC1234", new Carro("Uno", "abc-1234", 10).getPlaca());
        assertThrows(IllegalArgumentException.class, () -> new Carro("Uno", "123", 10));
        Carro carro = carro(1000);
        assertThrows(IllegalArgumentException.class, () -> carro.atualizarQuilometragem(900));
    }
}
