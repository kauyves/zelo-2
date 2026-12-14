package com.zelo.notificacao;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

// Canal 2: acrescenta o lembrete, uma linha por vez, em um arquivo de texto.
public class CanalArquivo implements CanalLembrete {

    private final Path arquivo;

    public CanalArquivo(Path arquivo) {
        this.arquivo = arquivo;
    }

    @Override
    public void enviar(Lembrete lembrete) {
        try {
            Path pasta = arquivo.toAbsolutePath().getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            Files.writeString(arquivo, lembrete.paraLinha() + System.lineSeparator(),
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível gravar em " + arquivo, e);
        }
    }
}
