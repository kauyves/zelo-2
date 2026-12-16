package com.zelo.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.zelo.app.ContextoZelo;
import com.zelo.app.DadosDemonstracao;
import com.zelo.enums.CategoriaServico;
import com.zelo.enums.StatusManutencao;
import com.zelo.exception.PersistenciaException;
import com.zelo.model.Carro;
import com.zelo.model.Manutencao;
import com.zelo.model.PrestadorServico;
import com.zelo.model.TarefaManutencao;
import com.zelo.prestadores.FiltroBusca;
import com.zelo.service.ItemPendencia;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Os dados gravados no SQLite precisam sobreviver ao fechar e reabrir o banco. */
class PersistenciaJdbcTest {

    @TempDir
    Path pasta;

    private ContextoZelo abrir() {
        return ContextoZelo.comBanco(new BancoDeDados(pasta.resolve("zelo-teste.db")),
            DadosDemonstracao.relogioDeReferencia());
    }

    @Test
    void criaOArquivoEAsTabelasSozinho() {
        BancoDeDados banco = new BancoDeDados(pasta.resolve("novo/zelo.db"));
        assertTrue(banco.getArquivo().toFile().exists());
    }

    @Test
    void bensTarefasEManutencoesSobrevivemAoReabrirOBanco() {
        ContextoZelo primeira = abrir();
        DadosDemonstracao.carregar(primeira);
        PrestadorServico oficina = primeira.prestadores().listar().get(0);
        TarefaManutencao oleo = primeira.tarefas().listarTodas().get(0);
        primeira.manutencoes().registrar(oleo.getId(), LocalDate.of(2026, 11, 10), 49_000.0, 250.0,
            oficina.getId(), "Óleo sintético");

        ContextoZelo segunda = abrir(); // outra "execução" do programa, mesmo arquivo

        assertEquals(3, segunda.bens().listar().size());
        assertEquals(3, segunda.tarefas().listarTodas().size());
        Carro carro = (Carro) segunda.bens().listar().get(0);
        assertEquals("HAA1234", carro.getPlaca());
        assertEquals(49_000.0, carro.getQuilometragemAtual());

        TarefaManutencao oleoRecarregada = segunda.tarefas().buscar(oleo.getId());
        assertEquals(LocalDate.of(2027, 5, 10), oleoRecarregada.getProximaData());
        assertEquals(59_000.0, oleoRecarregada.getProximaQuilometragem());

        List<Manutencao> historico = segunda.manutencoes().historico(oleo.getId());
        assertEquals(1, historico.size());
        assertEquals("Óleo sintético", historico.get(0).getObservacao());
        assertEquals("Oficina do Jair", historico.get(0).getPrestador().getNome());
    }

    @Test
    void painelDaSecao33ComDadosDoBancoDaOMesmoResultado() {
        DadosDemonstracao.carregar(abrir());

        List<ItemPendencia> painel = abrir().painel().listar();

        assertEquals(StatusManutencao.VENCIDA, painel.get(0).getStatus());
        assertEquals(-63L, painel.get(0).getDiasRestantes());
        assertEquals(1_100.0, painel.get(0).getKmRestantes());
        assertEquals(StatusManutencao.PROXIMA, painel.get(1).getStatus());
        assertEquals(3L, painel.get(1).getDiasRestantes());
        assertEquals(StatusManutencao.EM_DIA, painel.get(2).getStatus());
        assertEquals(38L, painel.get(2).getDiasRestantes());
    }

    @Test
    void prestadoresMantemCategoriaNotaELocalizacaoEABuscaFuncionaNoBanco() {
        DadosDemonstracao.carregar(abrir());

        ContextoZelo ctx = abrir();
        PrestadorServico jair = ctx.prestadores().buscar(1);
        assertEquals(CategoriaServico.MECANICO, jair.getCategoria());
        assertEquals(4.8, jair.getNotaMedia());
        assertEquals(-5.9938, jair.getLatitude());

        var resultados = ctx.busca().buscar(FiltroBusca.vazio()
            .aPartirDe(DadosDemonstracao.PONTO_LATITUDE, DadosDemonstracao.PONTO_LONGITUDE)
            .comCategoria(CategoriaServico.MECANICO).comRaioKm(30.0).comNotaMinima(4.5));
        assertEquals(List.of("Oficina do Jair", "Mecânica Central"),
            resultados.stream().map(r -> r.prestador().getNome()).toList());
    }

    @Test
    void favoritosEstaoNoBancoEODesfazerContinuaFuncionando() {
        ContextoZelo primeira = abrir();
        DadosDemonstracao.carregar(primeira);
        primeira.favoritos().favoritar(1);
        primeira.favoritos().favoritar(4);

        ContextoZelo segunda = abrir();
        assertEquals(List.of("Oficina do Jair", "Mecânica Central"),
            segunda.favoritos().listar().stream().map(PrestadorServico::getNome).toList());

        segunda.favoritos().favoritar(2);
        assertTrue(segunda.favoritos().desfazerUltima());
        assertFalse(segunda.favoritos().ehFavorito(2));
        assertTrue(segunda.favoritos().ehFavorito(1));
    }

    @Test
    void placaRepetidaEhRejeitadaMesmoComBanco() {
        ContextoZelo ctx = abrir();
        ctx.bens().cadastrarCarro("Gol", "ABC1D23", 10_000);
        assertThrows(IllegalArgumentException.class, () -> ctx.bens().cadastrarCarro("Outro", "abc-1d23", 5_000));
    }

    @Test
    void atualizarNaoDuplicaALinhaERemoverApagaDeVerdade() {
        ContextoZelo ctx = abrir();
        Carro carro = ctx.bens().cadastrarCarro("Gol", "ABC1D23", 10_000);
        ctx.bens().atualizarQuilometragem(carro.getId(), 12_000);
        ctx.bens().atualizarQuilometragem(carro.getId(), 13_000);

        assertEquals(1, abrir().bens().listar().size());
        assertEquals(13_000.0, abrir().bens().listar().get(0).getQuilometragemAtual());
    }

    @Test
    void bancoNaoPodeSerCriadoOndeNaoDaParaEscrever() {
        Path arquivoComoPasta = pasta.resolve("arquivo.txt");
        try {
            java.nio.file.Files.writeString(arquivoComoPasta, "x");
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
        assertThrows(PersistenciaException.class, () -> new BancoDeDados(arquivoComoPasta.resolve("zelo.db")));
    }
}
