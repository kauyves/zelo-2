package com.zelo.notificacao;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.zelo.enums.StatusManutencao;

// Mensagem de lembrete já pronta, independente do canal que vai entregá-la.

public record Lembrete(String titulo, String mensagem, StatusManutencao status, LocalDateTime geradoEm) {

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Formato de uma linha, usado pelos canais de texto. 

    public String paraLinha() {
        return "[" + geradoEm.format(DATA_HORA) + "] [" + status.getRotulo() + "] "
            + titulo + " - " + mensagem;
    }
}
