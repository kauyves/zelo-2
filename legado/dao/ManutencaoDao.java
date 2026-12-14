package com.dao;

@Dao
public interface ManutencaoDao {

    @Insert
    long inserir(ManutencaoEntity manutencao);

    @Query("SELECT * FROM manutencoes WHERE tarefaId = :tarefaId")
    List<ManutencaoEntity> listarPorTarefa(long tarefaId);

    @Query("SELECT * FROM manutencoes ORDER BY data DESC")
    List<ManutencaoEntity> listarTodas();
}