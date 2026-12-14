package com.dao;

@Dao
public interface TarefaDao {

    @Insert
    long inserir(TarefaEntity tarefa);

    @Update
    void atualizar(TarefaEntity tarefa);

    @Delete
    void excluir(TarefaEntity tarefa);

    @Query("SELECT * FROM tarefas WHERE bemId = :bemId")
    List<TarefaEntity> listarPorBem(long bemId);

    @Query("SELECT * FROM tarefas")
    List<TarefaEntity> listarTodas();
}