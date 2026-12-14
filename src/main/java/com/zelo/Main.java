package com.zelo;

import com.zelo.model.BemComum;
import com.zelo.model.Carro;
import com.zelo.model.PrestadorServico;
import com.zelo.model.TarefaManutencao;
import com.zelo.notificacao.CanalArquivo;
import com.zelo.notificacao.CanalConsole;
import com.zelo.notificacao.CanalEmailSimulado;
import com.zelo.repository.RepositorioEmMemoria;
import com.zelo.service.BemService;
import com.zelo.service.LembreteService;
import com.zelo.service.ManutencaoService;
import com.zelo.service.PainelPendencias;
import com.zelo.service.PrestadorService;
import com.zelo.service.TarefaService;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Demonstração de ponta a ponta (sem menu interativo ainda).
 * Rode com:  mvn compile exec:java
 */
public class Main {

    public static void main(String[] args) {
        // Data fixa para a saída ser sempre a mesma. Para usar a data real, troque por:
        // Clock relogio = Clock.systemDefaultZone();
        ZoneId zona = ZoneId.of("America/Fortaleza");
        Clock relogio = Clock.fixed(LocalDate.of(2026, 12, 14).atTime(9, 0).atZone(zona).toInstant(), zona);
        LocalDate hoje = LocalDate.now(relogio);

        // ---- Montagem das peças (quem usa quem) ----
        BemService bens = new BemService(new RepositorioEmMemoria<>());
        PrestadorService prestadores = new PrestadorService(new RepositorioEmMemoria<>());
        TarefaService tarefas = new TarefaService(new RepositorioEmMemoria<>(), bens, relogio);
        ManutencaoService manutencoes =
            new ManutencaoService(new RepositorioEmMemoria<>(), tarefas, bens, prestadores, relogio);
        PainelPendencias painel = new PainelPendencias(tarefas, relogio);
        // Canais de lembrete: para adicionar outro, basta passar mais uma implementação de CanalLembrete
        LembreteService lembretes = new LembreteService(painel, relogio,
            new CanalConsole(),
            new CanalArquivo(Path.of("lembretes.txt")),
            new CanalEmailSimulado("dono@zelo.app"));

        // ---- 1) Cadastrar bens ----
        Carro gol = bens.cadastrarCarro("Gol 2018", "ABC1D23", 45_000);
        BemComum caixa = bens.cadastrarBemComum("Caixa d'água", "Telhado");
        BemComum ar = bens.cadastrarBemComum("Ar-condicionado", "Sala");

        // ---- 2) Cadastrar tarefas (algumas com data base no passado, "última vez que fiz") ----
        TarefaManutencao oleo = tarefas.cadastrarPorAmbos(gol.getId(), "Troca de óleo", 6, 10_000,
            LocalDate.of(2026, 6, 20));
        TarefaManutencao filtroAr = tarefas.cadastrarPorTempo(gol.getId(), "Troca do filtro de ar", 12,
            LocalDate.of(2025, 11, 30));
        tarefas.cadastrarPorQuilometragem(gol.getId(), "Alinhamento e balanceamento", 10_000);
        tarefas.cadastrarPorTempo(caixa.getId(), "Limpeza da caixa d'água", 6, LocalDate.of(2026, 7, 20));
        tarefas.cadastrarPorTempo(ar.getId(), "Limpeza dos filtros", 3, LocalDate.of(2026, 9, 1));

        System.out.println(painel.formatar());

        // ---- 3) Registrar manutenção realizada: o vencimento é recalculado ----
        PrestadorServico oficina = prestadores.cadastrar("Oficina do Zé", "(85) 99999-0000",
            "Mecânica geral", "Rua das Flores, 100");
        manutencoes.registrar(filtroAr.getId(), hoje, 45_000.0, 85.90, oficina.getId(),
            "Filtro original");
        System.out.println("Filtro de ar trocado hoje. Próximo vencimento: " + filtroAr.getProximaData() + "\n");

        // ---- 4) O carro rodou mais; atualiza o odômetro ----
        bens.atualizarQuilometragem(gol.getId(), 54_700);

        System.out.println(painel.formatar());

        // ---- 5) Lembretes (console + arquivo + e-mail simulado) ----
        System.out.println("=== LEMBRETES ===");
        lembretes.enviarLembretes();
        System.out.println("\n(Os mesmos lembretes foram gravados em lembretes.txt)");
        System.out.println("Histórico do filtro de ar: " + manutencoes.historico(filtroAr.getId()).size()
            + " manutenção(ões) registrada(s). Óleo: " + oleo.getProximaData() + " / "
            + oleo.getProximaQuilometragem() + " km.");
    }
}
