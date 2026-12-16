package com.zelo.prestadores;

/** Padrão: Command (comportamental) — comando concreto: favoritar um prestador. */
// Padrão: Command
public class ComandoFavoritar implements Comando {

    private final CatalogoFavoritos catalogo;
    private final long prestadorId;
    private boolean alterou;

    public ComandoFavoritar(CatalogoFavoritos catalogo, long prestadorId) {
        this.catalogo = catalogo;
        this.prestadorId = prestadorId;
    }

    @Override
    public boolean executar() {
        alterou = catalogo.adicionar(prestadorId);
        return alterou;
    }

    @Override
    public void desfazer() {
        if (alterou) {
            catalogo.remover(prestadorId);
            alterou = false;
        }
    }
}
