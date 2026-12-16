package com.zelo.persistencia;

import com.zelo.exception.PersistenciaException;
import com.zelo.model.Bem;
import com.zelo.model.BemComum;
import com.zelo.model.Carro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Guarda bens (Carro e BemComum) na tabela "bens". A coluna "tipo" diz qual classe recriar. */
public class RepositorioBemJdbc extends RepositorioJdbc<Bem> {

    public RepositorioBemJdbc(BancoDeDados banco) {
        super(banco);
    }

    @Override
    protected String tabela() {
        return "bens";
    }

    @Override
    protected Bem mapear(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        String nome = rs.getString("nome");
        Bem bem;
        if ("CARRO".equals(tipo)) {
            bem = new Carro(nome, rs.getString("placa"), rs.getDouble("quilometragemAtual"));
        } else if ("COMUM".equals(tipo)) {
            bem = new BemComum(nome, rs.getString("local"));
        } else {
            throw new PersistenciaException("Tipo de bem desconhecido no banco: " + tipo);
        }
        bem.setId(rs.getLong("id"));
        return bem;
    }

    @Override
    protected int atualizar(Connection conexao, Bem bem) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(
            "UPDATE bens SET nome = ?, tipo = ?, placa = ?, quilometragemAtual = ?, local = ? WHERE id = ?")) {
            preencher(ps, bem);
            ps.setLong(6, bem.getId());
            return ps.executeUpdate();
        }
    }

    @Override
    protected void inserir(Connection conexao, Bem bem) throws SQLException {
        boolean comId = bem.getId() != null;
        String sql = comId
            ? "INSERT INTO bens (nome, tipo, placa, quilometragemAtual, local, id) VALUES (?, ?, ?, ?, ?, ?)"
            : "INSERT INTO bens (nome, tipo, placa, quilometragemAtual, local) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            preencher(ps, bem);
            if (comId) {
                ps.setLong(6, bem.getId());
            }
            executarInsercao(conexao, ps, bem);
        }
    }

    private void preencher(PreparedStatement ps, Bem bem) throws SQLException {
        ps.setString(1, bem.getNome());
        if (bem instanceof Carro carro) {
            ps.setString(2, "CARRO");
            ps.setString(3, carro.getPlaca());
            definirDouble(ps, 4, carro.getQuilometragemAtual());
            ps.setNull(5, java.sql.Types.VARCHAR);
        } else if (bem instanceof BemComum comum) {
            ps.setString(2, "COMUM");
            ps.setNull(3, java.sql.Types.VARCHAR);
            definirDouble(ps, 4, null);
            ps.setString(5, comum.getLocal());
        } else {
            throw new PersistenciaException("Tipo de bem sem suporte no banco: " + bem.getClass().getSimpleName());
        }
    }
}
