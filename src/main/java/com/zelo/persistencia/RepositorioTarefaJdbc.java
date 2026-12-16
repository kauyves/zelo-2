package com.zelo.persistencia;

import com.zelo.enums.TipoPeriodicidade;
import com.zelo.exception.PersistenciaException;
import com.zelo.model.Bem;
import com.zelo.model.TarefaManutencao;
import com.zelo.repository.Repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/** Guarda tarefas de manutenção na tabela "tarefas". O bem é carregado do repositório de bens. */
public class RepositorioTarefaJdbc extends RepositorioJdbc<TarefaManutencao> {

    private final Repositorio<Bem> bens;

    public RepositorioTarefaJdbc(BancoDeDados banco, Repositorio<Bem> bens) {
        super(banco);
        this.bens = bens;
    }

    @Override
    protected String tabela() {
        return "tarefas";
    }

    @Override
    protected TarefaManutencao mapear(ResultSet rs) throws SQLException {
        long bemId = rs.getLong("bemId");
        Bem bem = bens.buscarPorId(bemId)
            .orElseThrow(() -> new PersistenciaException("Tarefa ligada a um bem que não existe: id " + bemId));
        String proximaData = rs.getString("proximaData");
        TarefaManutencao tarefa = TarefaManutencao.restaurar(
            bem,
            rs.getString("descricao"),
            TipoPeriodicidade.valueOf(rs.getString("tipoPeriodicidade")),
            rs.getInt("intervaloMeses"),
            rs.getDouble("intervaloKm"),
            proximaData == null ? null : LocalDate.parse(proximaData),
            lerDouble(rs, "proximaQuilometragem"));
        tarefa.setId(rs.getLong("id"));
        return tarefa;
    }

    @Override
    protected int atualizar(Connection conexao, TarefaManutencao t) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(
            "UPDATE tarefas SET bemId = ?, descricao = ?, tipoPeriodicidade = ?, intervaloMeses = ?, "
                + "intervaloKm = ?, proximaData = ?, proximaQuilometragem = ? WHERE id = ?")) {
            preencher(ps, t);
            ps.setLong(8, t.getId());
            return ps.executeUpdate();
        }
    }

    @Override
    protected void inserir(Connection conexao, TarefaManutencao t) throws SQLException {
        boolean comId = t.getId() != null;
        String sql = comId
            ? "INSERT INTO tarefas (bemId, descricao, tipoPeriodicidade, intervaloMeses, intervaloKm, proximaData, "
                + "proximaQuilometragem, id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
            : "INSERT INTO tarefas (bemId, descricao, tipoPeriodicidade, intervaloMeses, intervaloKm, proximaData, "
                + "proximaQuilometragem) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            preencher(ps, t);
            if (comId) {
                ps.setLong(8, t.getId());
            }
            executarInsercao(conexao, ps, t);
        }
    }

    private void preencher(PreparedStatement ps, TarefaManutencao t) throws SQLException {
        if (t.getBem().getId() == null) {
            throw new PersistenciaException("Salve o bem antes de salvar a tarefa dele.");
        }
        ps.setLong(1, t.getBem().getId());
        ps.setString(2, t.getDescricao());
        ps.setString(3, t.getTipoPeriodicidade().name());
        ps.setInt(4, t.getIntervaloMeses());
        ps.setDouble(5, t.getIntervaloKm());
        ps.setString(6, t.getProximaData() == null ? null : t.getProximaData().toString());
        definirDouble(ps, 7, t.getProximaQuilometragem());
    }
}
