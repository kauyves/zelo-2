package com.zelo.service;

import com.zelo.notificacao.CanalLembrete;
import com.zelo.notificacao.Lembrete;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Gera lembretes das tarefas VENCIDAS e PRÓXIMAS e entrega em todos os canais registrados.
 * Conhece apenas a interface CanalLembrete, então novos canais não exigem alterar esta classe
 * nem a tarefa.
 */
public class LembreteService {

    private final PainelPendencias painel;
    private final Clock relogio;
    private final List<CanalLembrete> canais = new ArrayList<>();

    public LembreteService(PainelPendencias painel, Clock relogio, CanalLembrete... canais) {
        this.painel = painel;
        this.relogio = relogio;
        for (CanalLembrete canal : canais) {
            adicionarCanal(canal);
        }
    }

    public void adicionarCanal(CanalLembrete canal) {
        canais.add(canal);
    }

    /** Monta os lembretes (sem enviar), do mais urgente para o menos urgente. */
    public List<Lembrete> gerarLembretes() {
        LocalDateTime agora = LocalDateTime.now(relogio);
        return painel.listarUrgentes().stream()
            .map(item -> new Lembrete(
                item.getTarefa().getDescricao(),
                item.getTarefa().getBem() + ": " + item.descreverVencimento(),
                item.getStatus(),
                agora))
            .toList();
    }

    /**
     * Gera e envia para todos os canais. Se um canal falhar, os demais continuam
     * recebendo (a falha é informada em System.err).
     */
    public List<Lembrete> enviarLembretes() {
        List<Lembrete> lembretes = gerarLembretes();
        for (Lembrete lembrete : lembretes) {
            for (CanalLembrete canal : canais) {
                try {
                    canal.enviar(lembrete);
                } catch (RuntimeException e) {
                    System.err.println("Falha no canal " + canal.nome() + ": " + e.getMessage());
                }
            }
        }
        return lembretes;
    }
}
