package com.database;

@Entity(tableName = "tarefas")
public class TarefaEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long bemId;

    public String descricao;

    public String tipoPeriodicidade;

    public Integer intervaloMeses;

    public Double intervaloKm;

    public String proximaData;

    public Double proximaQuilometragem;
}