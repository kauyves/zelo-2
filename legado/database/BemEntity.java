package com.database;

@Entity(tableName = "bens")
public class BemEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String nome;

    // CARRO ou COMUM
    public String tipo;

    // Informações específicas de carro
    public String placa;
    public Double quilometragemAtual;

    // Informações dos demais bens
    public String local;
}
