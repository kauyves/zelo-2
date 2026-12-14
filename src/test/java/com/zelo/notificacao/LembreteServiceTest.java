package com.zelo.notificacao;

import com.zelo.CenarioTeste;
import com.zelo.enums.StatusManutencao;
import com.zelo.model.BemComum;
import com.zelo.service.LembreteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LembreteServiceTest {

    private final CenarioTeste c = new CenarioTeste();

    private void cadastrarVencidaProximaEEmDia() {
        BemComum casa = c.bens.cadastrarBemComum("Casa", "Rua X");
        c.tarefas.cadastrarPorTempo(casa.getId(), "vencida", 1, CenarioTeste.HOJE.minusMonths(3));
        c.tarefas.cadastrarPorTempo(casa.getId(), "próxima", 1, CenarioTeste.HOJE.plusDays(5).minusMonths(1));
        c.tarefas.cadastrarPorTempo(casa.getId(), "em dia", 6);
    }

    @Test
    void geraLembreteSoParaVencidasEProximas() {
        cadastrarVencidaProximaEEmDia();
        LembreteService service = new LembreteService(c.painel, c.relogio);

        List<Lembrete> lembretes = service.gerarLembretes();

        assertEquals(2, lembretes.size());
        assertEquals(StatusManutencao.VENCIDA, lembretes.get(0).status());
        assertEquals(StatusManutencao.PROXIMA, lembretes.get(1).status());
    }

    @Test
    void entregaEmTodosOsCanaisEPermiteNovoCanalSemMudarNada() {
        cadastrarVencidaProximaEEmDia();
        List<Lembrete> canalA = new ArrayList<>();
        List<Lembrete> canalB = new ArrayList<>();
        // CanalLembrete é interface funcional: um canal novo é só uma lambda/classe nova
        LembreteService service = new LembreteService(c.painel, c.relogio, canalA::add, canalB::add);

        service.enviarLembretes();

        assertEquals(2, canalA.size());
        assertEquals(2, canalB.size());
    }

    @Test
    void canalQueFalhaNaoImpedeOsDemais() {
        cadastrarVencidaProximaEEmDia();
        List<Lembrete> recebidos = new ArrayList<>();
        CanalLembrete quebrado = l -> {
            throw new IllegalStateException("sem rede");
        };
        LembreteService service = new LembreteService(c.painel, c.relogio, quebrado, recebidos::add);

        service.enviarLembretes();

        assertEquals(2, recebidos.size());
    }

    @Test
    void canalConsoleEEmailSimuladoEscrevemNaSaida() {
        cadastrarVencidaProximaEEmDia();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream saida = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        LembreteService service = new LembreteService(c.painel, c.relogio,
            new CanalConsole(saida), new CanalEmailSimulado("a@b.com", saida));

        service.enviarLembretes();

        String texto = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(texto.contains("[CONSOLE]"));
        assertTrue(texto.contains("[E-MAIL SIMULADO] Para: a@b.com"));
    }

    @Test
    void canalArquivoAcrescentaUmaLinhaPorLembrete(@TempDir Path pasta) throws IOException {
        cadastrarVencidaProximaEEmDia();
        Path arquivo = pasta.resolve("saida").resolve("lembretes.txt");
        LembreteService service = new LembreteService(c.painel, c.relogio, new CanalArquivo(arquivo));

        service.enviarLembretes();
        service.enviarLembretes(); // acrescenta, não sobrescreve

        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        assertEquals(4, linhas.size());
        assertTrue(linhas.get(0).contains("[VENCIDA]"));
    }
}
