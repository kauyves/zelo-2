package com.zelo.persistencia;

import com.zelo.exception.PersistenciaException;
import com.zelo.prestadores.CatalogoFavoritos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Favoritos guardados na tabela "favoritos" (ficam salvos entre uma execução e outra). */
public class FavoritosJdbc implements CatalogoFavoritos {

    private final BancoDeDados banco;

    public FavoritosJdbc(BancoDeDados banco) {
        this.banco = banco;
    }

    @Override
    public boolean adicionar(long prestadorId) {
        return executar("INSERT OR IGNORE INTO favoritos (prestadorId) VALUES (?)", prestadorId);
    }

    @Override
    public boolean remover(long prestadorId) {
        return executar("DELETE FROM favoritos WHERE prestadorId = ?", prestadorId);
    }

    @Override
    public List<Long> ids() {
        List<Long> ids = new ArrayList<>();
        try (Connection conexao = banco.abrir();
             PreparedStatement ps = conexao.prepareStatement("SELECT prestadorId FROM favoritos ORDER BY ordem");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getLong(1));
            }
            return ids;
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao listar favoritos: " + e.getMessage(), e);
        }
    }

    private boolean executar(String sql, long prestadorId) {
        try (Connection conexao = banco.abrir(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, prestadorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao atualizar favoritos: " + e.getMessage(), e);
        }
    }
}
