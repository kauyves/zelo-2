package com.zelo;

import com.zelo.repository.RepositorioEmMemoria;
import com.zelo.service.BemService;
import com.zelo.service.ManutencaoService;
import com.zelo.service.PainelPendencias;
import com.zelo.service.PrestadorService;
import com.zelo.service.TarefaService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/** Monta todos os services com repositórios em memória e relógio fixo (hoje = 14/12/2026). */
public class CenarioTeste {

    public static final ZoneId ZONA = ZoneId.of("America/Fortaleza");
    public static final LocalDate HOJE = LocalDate.of(2026, 12, 14);

    public final Clock relogio = Clock.fixed(HOJE.atTime(9, 0).atZone(ZONA).toInstant(), ZONA);
    public final BemService bens = new BemService(new RepositorioEmMemoria<>());
    public final PrestadorService prestadores = new PrestadorService(new RepositorioEmMemoria<>());
    public final TarefaService tarefas = new TarefaService(new RepositorioEmMemoria<>(), bens, relogio);
    public final ManutencaoService manutencoes =
        new ManutencaoService(new RepositorioEmMemoria<>(), tarefas, bens, prestadores, relogio);
    public final PainelPendencias painel = new PainelPendencias(tarefas, relogio);
}
