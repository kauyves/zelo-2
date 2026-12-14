package com.zelo.notificacao;

/**
 * Um canal de entrega de lembretes (console, arquivo, e-mail, SMS, push...).
 *
 * PARA CRIAR UM NOVO CANAL: implemente esta interface e registre a instância no
 * LembreteService. Não é preciso mexer em TarefaManutencao, PainelPendencias nem LembreteService.
 *
 * É uma interface funcional: em testes dá para usar lambda, ex.: lembrete -> lista.add(lembrete).
 */

@FunctionalInterface
public interface CanalLembrete {

    void enviar(Lembrete lembrete);

    /** Nome usado em mensagens de erro. */
    default String nome() {
        return getClass().getSimpleName();
    }
}
