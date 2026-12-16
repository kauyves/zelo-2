package com.zelo.app;

import com.zelo.enums.CategoriaServico;
import com.zelo.enums.CriterioOrdenacao;
import com.zelo.prestadores.FiltroBusca;
import com.zelo.prestadores.ResultadoBusca;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Demonstração da seção 3.3 do enunciado, sem menu: imprime o painel e as buscas esperadas.
 * Rode com:  mvn compile exec:java -Dexec.mainClass=com.zelo.app.DemoSecao33
 */
public class DemoSecao33 {

    public static void main(String[] args) {
        PrintStream saida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        executar(saida);
    }

    public static void executar(PrintStream saida) {
        ContextoZelo ctx = ContextoZelo.emMemoria(DadosDemonstracao.relogioDeReferencia());
        DadosDemonstracao.carregar(ctx);

        saida.println(ctx.painel().formatar());

        double lat = DadosDemonstracao.PONTO_LATITUDE;
        double lon = DadosDemonstracao.PONTO_LONGITUDE;

        saida.println("--- Todos os prestadores até 30 km (por distância) ---");
        imprimir(saida, ctx.busca().buscarProximos(lat, lon, 30));

        saida.println("\n--- Mecânico, raio 10 km ---");
        imprimir(saida, ctx.busca().buscar(FiltroBusca.vazio().aPartirDe(lat, lon)
            .comCategoria(CategoriaServico.MECANICO).comRaioKm(10.0)));

        saida.println("\n--- Mecânico, raio 30 km, nota mínima 4,5, por distância ---");
        imprimir(saida, ctx.busca().buscar(FiltroBusca.vazio().aPartirDe(lat, lon)
            .comCategoria(CategoriaServico.MECANICO).comRaioKm(30.0).comNotaMinima(4.5)
            .ordenadoPor(CriterioOrdenacao.DISTANCIA)));

        saida.println("\n--- Favoritos ---");
        ctx.favoritos().favoritar(1);
        saida.println("Após favoritar a Oficina do Jair: " + ctx.favoritos().listar());
        ctx.favoritos().desfazerUltima();
        saida.println("Após desfazer: " + ctx.favoritos().listar());
    }

    private static void imprimir(PrintStream saida, List<ResultadoBusca> resultados) {
        if (resultados.isEmpty()) {
            saida.println("(nenhum prestador encontrado)");
        }
        for (ResultadoBusca r : resultados) {
            saida.println(r.formatar() + "\n      contato: " + r.contato());
        }
    }
}
