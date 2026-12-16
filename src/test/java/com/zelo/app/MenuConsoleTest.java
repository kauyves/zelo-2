package com.zelo.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** O menu precisa aguentar entradas erradas sem encerrar o programa. */
class MenuConsoleTest {

    private static String rodar(ContextoZelo ctx, String... linhas) {
        String entrada = String.join("\n", linhas) + "\n";
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream saida = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new MenuConsole(ctx, new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)), saida).executar();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static ContextoZelo demo() {
        ContextoZelo ctx = ContextoZelo.emMemoria(DadosDemonstracao.relogioDeReferencia());
        DadosDemonstracao.carregar(ctx);
        return ctx;
    }

    @Test
    void painelMostraAsTresSituacoesDaSecao33() {
        String saida = rodar(demo(), "3", "0");
        assertTrue(saida.contains("[VENCIDA] Troca de óleo"));
        assertTrue(saida.contains("venceu há 63 dia(s)"));
        assertTrue(saida.contains("[PRÓXIMA] Limpeza"));
        assertTrue(saida.contains("[EM DIA] Filtro"));
    }

    @Test
    void buscaPeloMenuMecanicoRaio10DaSoOficinaDoJair() {
        // 2 = prestadores, 3 = buscar; nome, categoria, nota, latitude, longitude, raio, ordem; 0 = voltar; 0 = sair
        String saida = rodar(demo(), "2", "3", "", "mecânico", "", "-6,0010", "-40,2960", "10", "", "0", "0");
        assertTrue(saida.contains("Oficina do Jair"));
        assertTrue(saida.contains("0,8 km"));
        assertTrue(saida.contains("tel:+55"));
        assertTrue(!saida.contains("Mecânica Central"));
    }

    @Test
    void favoritarListarDesfazerPeloMenu() {
        String saida = rodar(demo(), "2", "4", "1", "6", "7", "6", "0", "0");
        assertTrue(saida.contains("Adicionado aos favoritos."));
        assertTrue(saida.contains("Última ação de favorito desfeita."));
        assertTrue(saida.contains("(nenhum favorito)"));
    }

    @Test
    void entradasInvalidasMostramMensagemEVoltamAoMenu() {
        String saida = rodar(demo(),
            "9",                  // opção inexistente no menu principal
            "2", "4", "abc",      // id que não é número
            "4", "999",           // prestador que não existe
            "3", "", "padeiro",   // categoria inexistente (a ação é abortada aqui)
            "3", "", "", "6",     // nota mínima fora de 0..5 (a ação é abortada aqui)
            "0", "0");
        assertTrue(saida.contains("Opção inválida."));
        assertTrue(saida.contains("'abc' não é um número inteiro válido."));
        assertTrue(saida.contains("Prestador não encontrado: id 999"));
        assertTrue(saida.contains("Categoria desconhecida: padeiro"));
        assertTrue(saida.contains("A nota mínima deve estar entre 0 e 5."));
        assertTrue(saida.contains("Até logo!"));
    }

    @Test
    void cadastrarCarroComDadosErradosNaoDerrubaOPrograma() {
        ContextoZelo ctx = ContextoZelo.emMemoria(DadosDemonstracao.relogioDeReferencia());
        String saida = rodar(ctx,
            "1", "1", "Gol", "XYZ", "1000",   // placa inválida
            "1", "Gol", "ABC1D23", "mil",     // km inválida
            "1", "Gol", "ABC1D23", "10.000,5".replace(".", ""), // vírgula decimal aceita
            "3", "0", "0");
        assertTrue(saida.contains("Placa inválida: XYZ"));
        assertTrue(saida.contains("'mil' não é um número válido."));
        assertTrue(saida.contains("Carro cadastrado."));
        assertEquals(1, ctx.bens().listar().size());
    }

    @Test
    void cadastrarPrestadorPeloMenuGuardaCategoriaNotaELocalizacao() {
        ContextoZelo ctx = ContextoZelo.emMemoria(DadosDemonstracao.relogioDeReferencia());
        String saida = rodar(ctx, "2", "1", "Dedetiza Já", "dedetizador", "(88) 98888-7777", "", "", "-6,01", "-40,29",
            "4,6", "0", "0");
        assertTrue(saida.contains("Prestador cadastrado com id 1."));
        var p = ctx.prestadores().buscar(1);
        assertEquals(4.6, p.getNotaMedia());
        assertEquals(-6.01, p.getLatitude());
    }

    @Test
    void registrarManutencaoPeloMenuRecalculaOVencimento() {
        ContextoZelo ctx = demo();
        // 1 = bens; 5 = registrar; tarefa 2 (caixa d'água); data; custo; sem prestador; sem observação
        String saida = rodar(ctx, "1", "5", "2", "12/11/2026", "150", "", "", "0", "0");
        assertTrue(saida.contains("Manutenção registrada."));
        assertEquals(java.time.LocalDate.of(2027, 5, 12), ctx.tarefas().buscar(2).getProximaData());
    }

    @Test
    void fimDaEntradaEncerraSemErro() {
        String saida = rodar(demo()); // nenhuma linha além da quebra inicial
        assertTrue(saida.contains("Entrada encerrada."));
    }
}
