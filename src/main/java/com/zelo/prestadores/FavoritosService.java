package com.zelo.prestadores;

import com.zelo.model.PrestadorServico;
import com.zelo.service.PrestadorService;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Padrão: Command (comportamental) — invocador.
 *
 * Favorita/desfavorita prestadores executando comandos e guarda os que mudaram algo numa pilha,
 * para poder desfazer a última ação (RF09). O histórico de desfazer vale só durante a execução do programa;
 * os favoritos em si ficam no {@link CatalogoFavoritos} (que pode ser o banco).
 */
// Padrão: Command
public class FavoritosService {

    private final PrestadorService prestadores;
    private final CatalogoFavoritos catalogo;
    private final Deque<Comando> historico = new ArrayDeque<>();

    public FavoritosService(PrestadorService prestadores, CatalogoFavoritos catalogo) {
        this.prestadores = prestadores;
        this.catalogo = catalogo;
    }

    /** Devolve false se o prestador já era favorito. Lança PrestadorNaoEncontradoException se o id não existe. */
    public boolean favoritar(long prestadorId) {
        prestadores.buscar(prestadorId);
        return executar(new ComandoFavoritar(catalogo, prestadorId));
    }

    /** Devolve false se o prestador não era favorito. Lança PrestadorNaoEncontradoException se o id não existe. */
    public boolean desfavoritar(long prestadorId) {
        prestadores.buscar(prestadorId);
        return executar(new ComandoDesfavoritar(catalogo, prestadorId));
    }

    /** Desfaz a última ação de favoritar/desfavoritar. Devolve false se não há nada para desfazer. */
    public boolean desfazerUltima() {
        Comando ultimo = historico.pollFirst();
        if (ultimo == null) {
            return false;
        }
        ultimo.desfazer();
        return true;
    }

    public boolean haAcaoParaDesfazer() {
        return !historico.isEmpty();
    }

    public boolean ehFavorito(long prestadorId) {
        return catalogo.ids().contains(prestadorId);
    }

    /** Favoritos, na ordem em que foram favoritados. */
    public List<PrestadorServico> listar() {
        Set<Long> ids = Set.copyOf(catalogo.ids());
        List<PrestadorServico> todos = prestadores.listar();
        return catalogo.ids().stream()
            .flatMap(id -> todos.stream().filter(p -> id.equals(p.getId())))
            .filter(p -> ids.contains(p.getId()))
            .collect(Collectors.toList());
    }

    private boolean executar(Comando comando) {
        boolean alterou = comando.executar();
        if (alterou) {
            historico.addFirst(comando);
        }
        return alterou;
    }
}
