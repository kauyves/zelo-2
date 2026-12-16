package com.zelo.persistencia;

import com.zelo.exception.PersistenciaException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Configuração do banco de dados SQLite (arquivo local, via JDBC).
 *
 * Ao ser criado, garante que o arquivo existe e que as tabelas estão criadas
 * (CREATE TABLE IF NOT EXISTS), então não precisa de nenhum passo manual de instalação.
 * Cada chamada a {@link #abrir()} devolve uma conexão nova, que quem chamou deve fechar
 * (use try-with-resources). As tabelas e colunas seguem o modelo já desenhado na pasta legado/.
 */
public class BancoDeDados {

    /** Variável de ambiente (ou propriedade -Dzelo.db) para escolher outro arquivo de banco. */
    public static final String VARIAVEL_ARQUIVO = "ZELO_DB";
    public static final String ARQUIVO_PADRAO = "zelo.db";

    static final List<String> ESQUEMA = List.of(
        """
        CREATE TABLE IF NOT EXISTS bens (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            nome TEXT NOT NULL,
            tipo TEXT NOT NULL CHECK (tipo IN ('CARRO', 'COMUM')),
            placa TEXT UNIQUE,
            quilometragemAtual REAL,
            local TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS prestadores (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            nome TEXT NOT NULL,
            categoria TEXT NOT NULL DEFAULT 'OUTRO',
            telefone TEXT,
            descricaoServico TEXT,
            endereco TEXT,
            latitude REAL,
            longitude REAL,
            notaMedia REAL NOT NULL DEFAULT 0 CHECK (notaMedia BETWEEN 0 AND 5)
        )""",
        """
        CREATE TABLE IF NOT EXISTS tarefas (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            bemId INTEGER NOT NULL REFERENCES bens (id) ON DELETE CASCADE,
            descricao TEXT NOT NULL,
            tipoPeriodicidade TEXT NOT NULL CHECK (tipoPeriodicidade IN ('TEMPO', 'QUILOMETRAGEM', 'AMBOS')),
            intervaloMeses INTEGER NOT NULL DEFAULT 0,
            intervaloKm REAL NOT NULL DEFAULT 0,
            proximaData TEXT,
            proximaQuilometragem REAL
        )""",
        """
        CREATE TABLE IF NOT EXISTS manutencoes (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            tarefaId INTEGER NOT NULL REFERENCES tarefas (id) ON DELETE CASCADE,
            data TEXT NOT NULL,
            quilometragem REAL,
            custo REAL NOT NULL CHECK (custo >= 0),
            prestadorId INTEGER REFERENCES prestadores (id) ON DELETE SET NULL,
            observacao TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS favoritos (
            ordem INTEGER PRIMARY KEY AUTOINCREMENT,
            prestadorId INTEGER NOT NULL UNIQUE REFERENCES prestadores (id) ON DELETE CASCADE
        )"""
    );

    private final String url;
    private final Path arquivo;

    public BancoDeDados(Path arquivo) {
        this.arquivo = arquivo.toAbsolutePath();
        this.url = "jdbc:sqlite:" + this.arquivo;
        inicializar();
    }

    /** Banco padrão: arquivo "zelo.db" na pasta atual, ou o caminho de ZELO_DB / -Dzelo.db. */
    public static BancoDeDados padrao() {
        String caminho = System.getProperty("zelo.db");
        if (caminho == null || caminho.isBlank()) {
            caminho = System.getenv(VARIAVEL_ARQUIVO);
        }
        if (caminho == null || caminho.isBlank()) {
            caminho = ARQUIVO_PADRAO;
        }
        return new BancoDeDados(Path.of(caminho));
    }

    public Path getArquivo() {
        return arquivo;
    }

    /** Abre uma conexão nova (com chaves estrangeiras ligadas). Quem chama deve fechar. */
    public Connection abrir() {
        try {
            Connection conexao = DriverManager.getConnection(url);
            try (Statement st = conexao.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
            return conexao;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível abrir o banco de dados " + arquivo, e);
        }
    }

    private void inicializar() {
        try {
            Path pasta = arquivo.getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível criar a pasta do banco: " + arquivo, e);
        }
        try (Connection conexao = abrir(); Statement st = conexao.createStatement()) {
            for (String comando : ESQUEMA) {
                st.execute(comando);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível criar as tabelas em " + arquivo, e);
        }
    }
}
