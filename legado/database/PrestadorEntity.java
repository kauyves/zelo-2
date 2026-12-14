package com.database;

@Entity(tableName = "prestadores")
public class PrestadorEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String nome;

    public String telefone;

    public String descricaoServico;

    public String endereco;

    public Double latitude;

    public Double longitude;
}