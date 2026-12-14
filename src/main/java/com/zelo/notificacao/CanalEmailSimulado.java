package com.zelo.notificacao;

import java.io.PrintStream;

// Canal 3: simula o envio de um e-mail (apenas imprime como seria a mensagem).
public class CanalEmailSimulado implements CanalLembrete {

    private final String destinatario;
    private final PrintStream saida;

    public CanalEmailSimulado(String destinatario) {
        this(destinatario, System.out);
    }

    public CanalEmailSimulado(String destinatario, PrintStream saida) {
        this.destinatario = destinatario;
        this.saida = saida;
    }

    @Override
    public void enviar(Lembrete lembrete) {
        saida.println("[E-MAIL SIMULADO] Para: " + destinatario
            + " | Assunto: Zelo - " + lembrete.titulo()
            + " | Mensagem: " + lembrete.mensagem());
    }
}
