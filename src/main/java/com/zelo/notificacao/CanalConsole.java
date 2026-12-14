package com.zelo.notificacao;

import java.io.PrintStream;

// Canal 1: escreve o lembrete no console.
public class CanalConsole implements CanalLembrete {

    private final PrintStream saida;

    public CanalConsole() {
        this(System.out);
    }

    public CanalConsole(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void enviar(Lembrete lembrete) {
        saida.println("[CONSOLE] " + lembrete.paraLinha());
    }
}
