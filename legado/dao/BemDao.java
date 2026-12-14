package com.dao;

@Dao
public interface BemDao {

    @Insert
    long inserir(BemEntity bem);

    @Update
    void atualizar(BemEntity bem);

    @Delete
    void excluir(BemEntity bem);

    @Query("SELECT * FROM bens ORDER BY nome ASC")
    List<BemEntity> listarTodos();

    @Query("SELECT * FROM bens WHERE id = :id")
    BemEntity buscarPorId(long id);
}
