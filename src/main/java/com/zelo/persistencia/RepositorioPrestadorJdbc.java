package com.zelo.persistencia;

import com.zelo.enums.CategoriaServico;
import com.zelo.model.PrestadorServico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Guarda prestadores na tabela "prestadores" (nome, categoria, telefone, localização e nota média). */
public class RepositorioPrestadorJdbc extends RepositorioJdbc<PrestadorServico> {

    public RepositorioPrestadorJdbc(BancoDeDados banco) {
        super(banco);
    }

    @Override
    protected String tabela() {
        return "prestadores";
    }

    @Override
    protected PrestadorServico mapear(ResultSet rs) throws SQLException {
        PrestadorServico.Builder builder = new PrestadorServico.Builder(rs.getString("nome"))
            .categoria(CategoriaServico.interpretar(rs.getString("categoria")))
            .telefone(rs.getString("telefone"))
            .descricaoServico(rs.getString("descricaoServico"))
            .endereco(rs.getString("endereco"))
            .notaMedia(rs.getDouble("notaMedia"));
        Double latitude = lerDouble(rs, "latitude");
        Double longitude = lerDouble(rs, "longitude");
        if (latitude != null && longitude != null) {
            builder.localizacao(latitude, longitude);
        }
        PrestadorServico prestador = builder.construir();
        prestador.setId(rs.getLong("id"));
        return prestador;
    }

    @Override
    protected int atualizar(Connection conexao, PrestadorServico p) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(
            "UPDATE prestadores SET nome = ?, categoria = ?, telefone = ?, descricaoServico = ?, endereco = ?, "
                + "latitude = ?, longitude = ?, notaMedia = ? WHERE id = ?")) {
            preencher(ps, p);
            ps.setLong(9, p.getId());
            return ps.executeUpdate();
        }
    }

    @Override
    protected void inserir(Connection conexao, PrestadorServico p) throws SQLException {
        boolean comId = p.getId() != null;
        String sql = comId
            ? "INSERT INTO prestadores (nome, categoria, telefone, descricaoServico, endereco, latitude, longitude, "
                + "notaMedia, id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
            : "INSERT INTO prestadores (nome, categoria, telefone, descricaoServico, endereco, latitude, longitude, "
                + "notaMedia) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            preencher(ps, p);
            if (comId) {
                ps.setLong(9, p.getId());
            }
            executarInsercao(conexao, ps, p);
        }
    }

    private void preencher(PreparedStatement ps, PrestadorServico p) throws SQLException {
        ps.setString(1, p.getNome());
        ps.setString(2, p.getCategoria().name());
        ps.setString(3, p.getTelefone());
        ps.setString(4, p.getDescricaoServico());
        ps.setString(5, p.getEndereco());
        definirDouble(ps, 6, p.getLatitude());
        definirDouble(ps, 7, p.getLongitude());
        ps.setDouble(8, p.getNotaMedia());
    }
}
