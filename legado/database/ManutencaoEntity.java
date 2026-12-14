package com.database;

@Entity(tableName = "manutencoes")
public class ManutencaoEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long tarefaId;

    public String data;

    public Double quilometragem;

    public double custo;

    public Long prestadorId;

    public String observacao;
}