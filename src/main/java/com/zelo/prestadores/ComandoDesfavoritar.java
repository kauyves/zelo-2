package com.zelo.prestadores;

/** Padrão: Command (comportamental) — comando concreto: desfavoritar um prestador. */
// Padrão: Command
public class ComandoDesfavoritar implements Comando {

    private final CatalogoFavoritos catalogo;
    private final long prestadorId;
    private boolean alterou;

    public ComandoDesfavoritar(CatalogoFavoritos catalogo, long prestadorId) {
        this.catalogo = catalogo;
        this.prestadorId = prestadorId;
    }

    @Override
    public boolean executar() {
        alterou = catalogo.remover(prestadorId);
        return alterou;
    }

    @Override
    public void desfazer() {
        if (alterou) {
            catalogo.adicionar(prestadorId);
            alterou = false;
        }
    }
}
