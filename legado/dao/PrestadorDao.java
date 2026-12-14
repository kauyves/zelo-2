package com.dao;

@Dao
public interface PrestadorDao {

    @Insert
    long inserir(PrestadorEntity prestador);

    @Update
    void atualizar(PrestadorEntity prestador);

    @Delete
    void excluir(PrestadorEntity prestador);

    @Query("SELECT * FROM prestadores")
    List<PrestadorEntity> listarTodos();
}