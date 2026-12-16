package com.zelo.app;

import com.zelo.notificacao.CanalArquivo;
import com.zelo.notificacao.CanalConsole;
import com.zelo.persistencia.BancoDeDados;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;

/**
 * Ponto de entrada do aplicativo (menu de console).
 *
 * <pre>
 * mvn compile exec:java                           menu, dados salvos em zelo.db
 * mvn compile exec:java -Dexec.args="--db x.db"   menu, usando outro arquivo de banco
 * mvn compile exec:java -Dexec.args="--demo"      menu com os dados da seção 3.3 (em memória, data 12/11/2026)
 * </pre>
 */
public class AppZelo {

    public static void main(String[] args) {
        PrintStream saida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        boolean demo = false;
        Path arquivoBanco = null;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--demo" -> demo = true;
                case "--db" -> {
                    if (i + 1 >= args.length) {
                        saida.println("Use: --db <arquivo>");
                        return;
                    }
                    arquivoBanco = Path.of(args[++i]);
                }
                default -> {
                    saida.println("Uso: AppZelo [--demo] [--db <arquivo>]");
                    return;
                }
            }
        }

        CanalConsole console = new CanalConsole(saida);
        CanalArquivo arquivo = new CanalArquivo(Path.of("lembretes.txt"));
        ContextoZelo ctx;
        if (demo) {
            ctx = ContextoZelo.emMemoria(DadosDemonstracao.relogioDeReferencia(), console, arquivo);
            DadosDemonstracao.carregar(ctx);
            saida.println("Modo demonstração: dados da seção 3.3 em memória, data de referência 12/11/2026.");
        } else {
            BancoDeDados banco = arquivoBanco == null ? BancoDeDados.padrao() : new BancoDeDados(arquivoBanco);
            ctx = ContextoZelo.comBanco(banco, Clock.systemDefaultZone(), console, arquivo);
            saida.println("Banco de dados: " + banco.getArquivo());
        }
        new MenuConsole(ctx, System.in, saida).executar();
    }
}
