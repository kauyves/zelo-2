package com.zelo.app;

import com.zelo.enums.CategoriaServico;
import com.zelo.enums.CriterioOrdenacao;
import com.zelo.exception.PersistenciaException;
import com.zelo.model.Bem;
import com.zelo.model.Manutencao;
import com.zelo.model.PrestadorServico;
import com.zelo.model.TarefaManutencao;
import com.zelo.notificacao.Lembrete;
import com.zelo.prestadores.FiltroBusca;
import com.zelo.prestadores.ResultadoBusca;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

/**
 * Interface de console do Zelo: menus numerados para bens/manutenções e prestadores.
 *
 * Entradas inválidas (número errado, data fora do formato, id que não existe...) mostram uma mensagem
 * e voltam ao menu, sem encerrar o programa. O fim da entrada (Ctrl+D / Ctrl+Z) sai com educação.
 */
public class MenuConsole {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ContextoZelo ctx;
    private final BufferedReader entrada;
    private final PrintStream saida;

    public MenuConsole(ContextoZelo ctx, InputStream entrada, PrintStream saida) {
        this.ctx = ctx;
        this.entrada = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        this.saida = saida;
    }

    /** Fica no menu até o usuário escolher "Sair" ou a entrada acabar. */
    public void executar() {
        try {
            menuPrincipal();
        } catch (EntradaEncerrada e) {
            saida.println();
            saida.println("Entrada encerrada. Até logo!");
        }
    }

    // ================= Menus =================

    private void menuPrincipal() {
        while (true) {
            saida.println();
            saida.println("=== ZELO — manutenções e prestadores ===");
            saida.println("1) Bens e manutenções");
            saida.println("2) Prestadores de serviço");
            saida.println("3) Painel de pendências");
            saida.println("4) Enviar lembretes");
            saida.println("0) Sair");
            switch (ler("Escolha")) {
                case "1" -> menuBens();
                case "2" -> menuPrestadores();
                case "3" -> tentar(() -> saida.print(ctx.painel().formatar()));
                case "4" -> tentar(this::enviarLembretes);
                case "0" -> {
                    saida.println("Até logo!");
                    return;
                }
                default -> saida.println("Opção inválida.");
            }
        }
    }

    private void menuBens() {
        while (true) {
            saida.println();
            saida.println("--- Bens e manutenções ---");
            saida.println("1) Cadastrar carro");
            saida.println("2) Cadastrar bem comum (caixa d'água, ar-condicionado...)");
            saida.println("3) Listar bens");
            saida.println("4) Cadastrar tarefa de manutenção");
            saida.println("5) Registrar manutenção realizada");
            saida.println("6) Atualizar quilometragem do carro");
            saida.println("7) Ver histórico de uma tarefa");
            saida.println("0) Voltar");
            switch (ler("Escolha")) {
                case "1" -> tentar(this::cadastrarCarro);
                case "2" -> tentar(this::cadastrarBemComum);
                case "3" -> tentar(this::listarBens);
                case "4" -> tentar(this::cadastrarTarefa);
                case "5" -> tentar(this::registrarManutencao);
                case "6" -> tentar(this::atualizarQuilometragem);
                case "7" -> tentar(this::verHistorico);
                case "0" -> {
                    return;
                }
                default -> saida.println("Opção inválida.");
            }
        }
    }

    private void menuPrestadores() {
        while (true) {
            saida.println();
            saida.println("--- Prestadores de serviço ---");
            saida.println("1) Cadastrar prestador");
            saida.println("2) Listar prestadores");
            saida.println("3) Buscar prestadores (nome, categoria, nota, raio)");
            saida.println("4) Favoritar prestador");
            saida.println("5) Desfavoritar prestador");
            saida.println("6) Listar favoritos");
            saida.println("7) Desfazer última ação de favorito");
            saida.println("0) Voltar");
            switch (ler("Escolha")) {
                case "1" -> tentar(this::cadastrarPrestador);
                case "2" -> tentar(this::listarPrestadores);
                case "3" -> tentar(this::buscarPrestadores);
                case "4" -> tentar(this::favoritar);
                case "5" -> tentar(this::desfavoritar);
                case "6" -> tentar(this::listarFavoritos);
                case "7" -> tentar(this::desfazerFavorito);
                case "0" -> {
                    return;
                }
                default -> saida.println("Opção inválida.");
            }
        }
    }

    // ================= Bens e manutenções =================

    private void cadastrarCarro() {
        String nome = ler("Nome do carro (ex.: Gol 2018)");
        String placa = ler("Placa");
        double km = lerDouble("Quilometragem atual");
        ctx.bens().cadastrarCarro(nome, placa, km);
        saida.println("Carro cadastrado.");
    }

    private void cadastrarBemComum() {
        String nome = ler("Nome do bem");
        String local = ler("Local");
        ctx.bens().cadastrarBemComum(nome, local);
        saida.println("Bem cadastrado.");
    }

    private void listarBens() {
        List<Bem> bens = ctx.bens().listar();
        if (bens.isEmpty()) {
            saida.println("(nenhum bem cadastrado)");
        }
        for (Bem bem : bens) {
            saida.println(bem.getId() + ") " + bem);
        }
    }

    private void cadastrarTarefa() {
        listarBens();
        long bemId = lerLong("Id do bem");
        String descricao = ler("Descrição da tarefa (ex.: Troca de óleo)");
        saida.println("Periodicidade: 1) por tempo  2) por quilometragem  3) por ambos (vale o que vencer primeiro)");
        String tipo = ler("Escolha");
        switch (tipo) {
            case "1" -> {
                int meses = lerInt("Intervalo em meses");
                LocalDate base = lerDataOuHoje("Data da última vez (dd/MM/aaaa, Enter = hoje)");
                ctx.tarefas().cadastrarPorTempo(bemId, descricao, meses, base);
            }
            case "2" -> ctx.tarefas().cadastrarPorQuilometragem(bemId, descricao, lerDouble("Intervalo em km"));
            case "3" -> {
                int meses = lerInt("Intervalo em meses");
                double km = lerDouble("Intervalo em km");
                LocalDate base = lerDataOuHoje("Data da última vez (dd/MM/aaaa, Enter = hoje)");
                ctx.tarefas().cadastrarPorAmbos(bemId, descricao, meses, km, base);
            }
            default -> throw new IllegalArgumentException("Periodicidade inválida: " + tipo);
        }
        saida.println("Tarefa cadastrada.");
    }

    private void registrarManutencao() {
        listarTarefas();
        long tarefaId = lerLong("Id da tarefa realizada");
        TarefaManutencao tarefa = ctx.tarefas().buscar(tarefaId);
        LocalDate data = lerDataOuHoje("Data (dd/MM/aaaa, Enter = hoje)");
        Double km = tarefa.getBem().possuiQuilometragem() ? lerDouble("Quilometragem do carro agora") : null;
        double custo = lerDouble("Custo (R$)");
        Long prestadorId = null;
        String textoPrestador = lerOpcional("Id do prestador (Enter = fiz eu mesmo)");
        if (textoPrestador != null) {
            prestadorId = converterLong(textoPrestador);
        }
        String observacao = lerOpcional("Observação (Enter = nenhuma)");
        ctx.manutencoes().registrar(tarefaId, data, km, custo, prestadorId, observacao);
        saida.println("Manutenção registrada. Próximo vencimento recalculado.");
    }

    private void atualizarQuilometragem() {
        listarBens();
        long id = lerLong("Id do carro");
        double km = lerDouble("Nova quilometragem");
        ctx.bens().atualizarQuilometragem(id, km);
        saida.println("Quilometragem atualizada.");
    }

    private void verHistorico() {
        listarTarefas();
        long tarefaId = lerLong("Id da tarefa");
        ctx.tarefas().buscar(tarefaId);
        List<Manutencao> historico = ctx.manutencoes().historico(tarefaId);
        if (historico.isEmpty()) {
            saida.println("(nenhuma manutenção registrada para esta tarefa)");
        }
        for (Manutencao m : historico) {
            String prestador = m.getPrestador() == null ? "feito pelo próprio usuário" : m.getPrestador().getNome();
            saida.println(String.format(PT_BR, "%s | R$ %.2f | %s%s", m.getData().format(DATA), m.getCusto(), prestador,
                m.getObservacao() == null || m.getObservacao().isBlank() ? "" : " | " + m.getObservacao()));
        }
    }

    private void listarTarefas() {
        List<TarefaManutencao> tarefas = ctx.tarefas().listarTodas();
        if (tarefas.isEmpty()) {
            saida.println("(nenhuma tarefa cadastrada)");
        }
        for (TarefaManutencao t : tarefas) {
            saida.println(t.getId() + ") " + t);
        }
    }

    private void enviarLembretes() {
        List<Lembrete> enviados = ctx.lembretes().enviarLembretes();
        saida.println(enviados.isEmpty()
            ? "Nenhuma tarefa vencida ou próxima de vencer."
            : enviados.size() + " lembrete(s) enviado(s) pelos canais configurados.");
    }

    // ================= Prestadores =================

    private void cadastrarPrestador() {
        String nome = ler("Nome");
        PrestadorServico.Builder builder = new PrestadorServico.Builder(nome);
        saida.println("Categorias: " + nomesDasCategorias());
        builder.categoria(CategoriaServico.interpretar(ler("Categoria")));
        builder.telefone(lerOpcional("Telefone com DDD (Enter = não informar)"));
        builder.descricaoServico(lerOpcional("Descrição do serviço (Enter = não informar)"));
        builder.endereco(lerOpcional("Endereço (Enter = não informar)"));
        Double latitude = lerDoubleOpcional("Latitude (Enter = não informar)");
        if (latitude != null) {
            builder.localizacao(latitude, lerDouble("Longitude"));
        }
        Double nota = lerDoubleOpcional("Nota média de 0 a 5 (Enter = sem nota)");
        if (nota != null) {
            builder.notaMedia(nota);
        }
        PrestadorServico salvo = ctx.prestadores().cadastrar(builder.construir());
        saida.println("Prestador cadastrado com id " + salvo.getId() + ".");
    }

    private void listarPrestadores() {
        List<PrestadorServico> todos = ctx.prestadores().listar();
        if (todos.isEmpty()) {
            saida.println("(nenhum prestador cadastrado)");
        }
        for (PrestadorServico p : todos) {
            saida.println(p.getId() + ") " + p.getNome() + " — " + p.getCategoria().getRotulo()
                + String.format(PT_BR, " — nota %.1f", p.getNotaMedia())
                + (ctx.favoritos().ehFavorito(p.getId()) ? " ★" : ""));
        }
    }

    private void buscarPrestadores() {
        saida.println("Deixe em branco (Enter) o filtro que não quiser usar.");
        FiltroBusca filtro = FiltroBusca.vazio().comNome(lerOpcional("Nome contém"));

        saida.println("Categorias: " + nomesDasCategorias());
        String categoria = lerOpcional("Categoria");
        if (categoria != null) {
            filtro = filtro.comCategoria(CategoriaServico.interpretar(categoria));
        }
        filtro = filtro.comNotaMinima(lerDoubleOpcional("Nota mínima (0 a 5)"));

        Double latitude = lerDoubleOpcional("Latitude do ponto de busca");
        if (latitude != null) {
            filtro = filtro.aPartirDe(latitude, lerDouble("Longitude do ponto de busca"));
            filtro = filtro.comRaioKm(lerDoubleOpcional("Raio em km"));
        }

        String ordem = lerOpcional("Ordenar por: 1) distância  2) nota (Enter = padrão)");
        if ("1".equals(ordem)) {
            filtro = filtro.ordenadoPor(CriterioOrdenacao.DISTANCIA);
        } else if ("2".equals(ordem)) {
            filtro = filtro.ordenadoPor(CriterioOrdenacao.NOTA);
        } else if (ordem != null) {
            throw new IllegalArgumentException("Ordenação inválida: " + ordem);
        }

        List<ResultadoBusca> resultados = ctx.busca().buscar(filtro);
        if (resultados.isEmpty()) {
            saida.println("Nenhum prestador encontrado com esses filtros.");
        }
        for (ResultadoBusca r : resultados) {
            saida.println(r.prestador().getId() + ") " + r.formatar());
            saida.println("      contato: " + r.contato());
        }
    }

    private void favoritar() {
        listarPrestadores();
        long id = lerLong("Id do prestador a favoritar");
        saida.println(ctx.favoritos().favoritar(id) ? "Adicionado aos favoritos." : "Esse prestador já era favorito.");
    }

    private void desfavoritar() {
        listarFavoritos();
        long id = lerLong("Id do prestador a desfavoritar");
        saida.println(ctx.favoritos().desfavoritar(id) ? "Removido dos favoritos." : "Esse prestador não era favorito.");
    }

    private void listarFavoritos() {
        List<PrestadorServico> favoritos = ctx.favoritos().listar();
        if (favoritos.isEmpty()) {
            saida.println("(nenhum favorito)");
        }
        for (PrestadorServico p : favoritos) {
            saida.println(p.getId() + ") " + p.getNome() + " — " + p.getCategoria().getRotulo()
                + " — " + p.getTelefone());
        }
    }

    private void desfazerFavorito() {
        saida.println(ctx.favoritos().desfazerUltima()
            ? "Última ação de favorito desfeita."
            : "Não há nenhuma ação de favorito para desfazer.");
    }

    // ================= Entrada e tratamento de erros =================

    /** Executa uma ação; qualquer erro de uso vira mensagem e o programa continua. */
    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (EntradaEncerrada e) {
            throw e;
        } catch (IllegalArgumentException | NoSuchElementException | PersistenciaException e) {
            saida.println("Não foi possível concluir: " + e.getMessage());
        } catch (RuntimeException e) {
            saida.println("Erro inesperado: " + e);
        }
    }

    private String ler(String pergunta) {
        saida.print(pergunta + ": ");
        saida.flush();
        try {
            String linha = entrada.readLine();
            if (linha == null) {
                throw new EntradaEncerrada();
            }
            return linha.trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Devolve null se o usuário só apertou Enter. */
    private String lerOpcional(String pergunta) {
        String texto = ler(pergunta);
        return texto.isEmpty() ? null : texto;
    }

    private int lerInt(String pergunta) {
        String texto = ler(pergunta);
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + texto + "' não é um número inteiro válido.");
        }
    }

    private long lerLong(String pergunta) {
        return converterLong(ler(pergunta));
    }

    private static long converterLong(String texto) {
        try {
            return Long.parseLong(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + texto + "' não é um número inteiro válido.");
        }
    }

    private double lerDouble(String pergunta) {
        return converterDouble(ler(pergunta));
    }

    private Double lerDoubleOpcional(String pergunta) {
        String texto = lerOpcional(pergunta);
        return texto == null ? null : converterDouble(texto);
    }

    // Aceita vírgula ou ponto como separador decimal (ex.: "4,8" ou "4.8").
    private static double converterDouble(String texto) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + texto + "' não é um número válido.");
        }
    }

    private LocalDate lerDataOuHoje(String pergunta) {
        String texto = ler(pergunta);
        if (texto.isEmpty()) {
            return LocalDate.now(ctx.relogio());
        }
        try {
            return LocalDate.parse(texto, DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida: use o formato dd/MM/aaaa (ex.: 25/12/2026).");
        }
    }

    private static String nomesDasCategorias() {
        StringBuilder sb = new StringBuilder();
        for (CategoriaServico c : CategoriaServico.values()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(c.name().toLowerCase(PT_BR));
        }
        return sb.toString();
    }

    /** Sinaliza que a entrada acabou (Ctrl+D / Ctrl+Z), para sair do menu sem erro. */
    private static class EntradaEncerrada extends RuntimeException {
        EntradaEncerrada() {
            super("entrada encerrada", null, false, false);
        }
    }
}
