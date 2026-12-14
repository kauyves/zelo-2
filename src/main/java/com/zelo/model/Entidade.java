package com.zelo.model;

//* Base de tudo que é guardado em repositório: fornece o identificador. 
public abstract class Entidade {

    private Long id;

    public Long getId() {
        return id;
    }

    // Chamado pelo repositório ao salvar pela primeira vez. Não use em outros lugares.
    
    public void setId(Long id) {
        this.id = id;
    }
}
