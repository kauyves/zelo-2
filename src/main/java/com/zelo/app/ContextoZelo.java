package com.zelo.app;

import com.zelo.model.Bem;
import com.zelo.model.Manutencao;
import com.zelo.model.PrestadorServico;
import com.zelo.model.TarefaManutencao;
import com.zelo.notificacao.CanalLembrete;
import com.zelo.persistencia.BancoDeDados;
import com.zelo.persistencia.FavoritosJdbc;
import com.zelo.persistencia.RepositorioBemJdbc;
import com.zelo.persistencia.RepositorioManutencaoJdbc;
import com.zelo.persistencia.RepositorioPrestadorJdbc;
import com.zelo.persistencia.RepositorioTarefaJdbc;
import com.zelo.prestadores.BuscaPrestadoresFacade;
import com.zelo.prestadores.CatalogoFavoritos;
import com.zelo.prestadores.FavoritosEmMemoria;
import com.zelo.prestadores.FavoritosService;
import com.zelo.repository.Repositorio;
import com.zelo.repository.RepositorioEmMemoria;
import com.zelo.service.BemService;
import com.zelo.service.LembreteService;
import com.zelo.service.ManutencaoService;
import com.zelo.service.PainelPendencias;
import com.zelo.service.PrestadorService;
import com.zelo.service.TarefaService;

import java.time.Clock;

/**
 * Monta o aplicativo inteiro: escolhe onde os dados ficam (memória ou banco SQLite)
 * e liga os services entre si. Menu, demo e testes usam esta classe e não precisam saber
 * qual armazenamento está por baixo, porque os services só conhecem a interface Repositorio.
 */
public class ContextoZelo {

    private final Clock relogio;
    private final BemService bens;
    private final PrestadorService prestadores;
    private final TarefaService tarefas;
    private final ManutencaoService manutencoes;
    private final PainelPendencias painel;
    private final LembreteService lembretes;
    private final BuscaPrestadoresFacade busca;
    private final FavoritosService favoritos;

    private ContextoZelo(Clock relogio, Repositorio<Bem> repoBens, Repositorio<PrestadorServico> repoPrestadores,
                         Repositorio<TarefaManutencao> repoTarefas, Repositorio<Manutencao> repoManutencoes,
                         CatalogoFavoritos catalogoFavoritos, CanalLembrete[] canais) {
        this.relogio = relogio;
        this.bens = new BemService(repoBens);
        this.prestadores = new PrestadorService(repoPrestadores);
        this.tarefas = new TarefaService(repoTarefas, bens, relogio);
        this.manutencoes = new ManutencaoService(repoManutencoes, tarefas, bens, prestadores, relogio);
        this.painel = new PainelPendencias(tarefas, relogio);
        this.lembretes = new LembreteService(painel, relogio, canais);
        this.busca = new BuscaPrestadoresFacade(prestadores);
        this.favoritos = new FavoritosService(prestadores, catalogoFavoritos);
    }

    /** Tudo em memória: os dados somem ao fechar o programa (bom para demonstração e testes). */
    public static ContextoZelo emMemoria(Clock relogio, CanalLembrete... canais) {
        return new ContextoZelo(relogio, new RepositorioEmMemoria<>(), new RepositorioEmMemoria<>(),
            new RepositorioEmMemoria<>(), new RepositorioEmMemoria<>(), new FavoritosEmMemoria(), canais);
    }

    /** Tudo no banco SQLite: os dados continuam salvos na próxima execução. */
    public static ContextoZelo comBanco(BancoDeDados banco, Clock relogio, CanalLembrete... canais) {
        Repositorio<Bem> repoBens = new RepositorioBemJdbc(banco);
        Repositorio<PrestadorServico> repoPrestadores = new RepositorioPrestadorJdbc(banco);
        Repositorio<TarefaManutencao> repoTarefas = new RepositorioTarefaJdbc(banco, repoBens);
        Repositorio<Manutencao> repoManutencoes = new RepositorioManutencaoJdbc(banco, repoTarefas, repoPrestadores);
        return new ContextoZelo(relogio, repoBens, repoPrestadores, repoTarefas, repoManutencoes,
            new FavoritosJdbc(banco), canais);
    }

    public Clock relogio() {
        return relogio;
    }

    public BemService bens() {
        return bens;
    }

    public PrestadorService prestadores() {
        return prestadores;
    }

    public TarefaService tarefas() {
        return tarefas;
    }

    public ManutencaoService manutencoes() {
        return manutencoes;
    }

    public PainelPendencias painel() {
        return painel;
    }

    public LembreteService lembretes() {
        return lembretes;
    }

    public BuscaPrestadoresFacade busca() {
        return busca;
    }

    public FavoritosService favoritos() {
        return favoritos;
    }
}
