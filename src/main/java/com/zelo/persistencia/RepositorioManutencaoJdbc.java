package com.zelo.persistencia;

import com.zelo.exception.PersistenciaException;
import com.zelo.model.Manutencao;
import com.zelo.model.PrestadorServico;
import com.zelo.model.TarefaManutencao;
import com.zelo.repository.Repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

/** Guarda o histórico de manutenções realizadas na tabela "manutencoes". */
public class RepositorioManutencaoJdbc extends RepositorioJdbc<Manutencao> {

    private final Repositorio<TarefaManutencao> tarefas;
    private final Repositorio<PrestadorServico> prestadores;

    public RepositorioManutencaoJdbc(BancoDeDados banco, Repositorio<TarefaManutencao> tarefas,
                                     Repositorio<PrestadorServico> prestadores) {
        super(banco);
        this.tarefas = tarefas;
        this.prestadores = prestadores;
    }

    @Override
    protected String tabela() {
        return "manutencoes";
    }

    @Override
    protected Manutencao mapear(ResultSet rs) throws SQLException {
        long tarefaId = rs.getLong("tarefaId");
        TarefaManutencao tarefa = tarefas.buscarPorId(tarefaId)
            .orElseThrow(() -> new PersistenciaException("Manutenção ligada a uma tarefa que não existe: id " + tarefaId));
        long prestadorId = rs.getLong("prestadorId");
        PrestadorServico prestador = rs.wasNull() ? null : prestadores.buscarPorId(prestadorId).orElse(null);
        Manutencao manutencao = new Manutencao(
            tarefa,
            LocalDate.parse(rs.getString("data")),
            lerDouble(rs, "quilometragem"),
            rs.getDouble("custo"),
            prestador,
            rs.getString("observacao"));
        manutencao.setId(rs.getLong("id"));
        return manutencao;
    }

    @Override
    protected int atualizar(Connection conexao, Manutencao m) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(
            "UPDATE manutencoes SET tarefaId = ?, data = ?, quilometragem = ?, custo = ?, prestadorId = ?, "
                + "observacao = ? WHERE id = ?")) {
            preencher(ps, m);
            ps.setLong(7, m.getId());
            return ps.executeUpdate();
        }
    }

    @Override
    protected void inserir(Connection conexao, Manutencao m) throws SQLException {
        boolean comId = m.getId() != null;
        String sql = comId
            ? "INSERT INTO manutencoes (tarefaId, data, quilometragem, custo, prestadorId, observacao, id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)"
            : "INSERT INTO manutencoes (tarefaId, data, quilometragem, custo, prestadorId, observacao) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            preencher(ps, m);
            if (comId) {
                ps.setLong(7, m.getId());
            }
            executarInsercao(conexao, ps, m);
        }
    }

    private void preencher(PreparedStatement ps, Manutencao m) throws SQLException {
        if (m.getTarefa().getId() == null) {
            throw new PersistenciaException("Salve a tarefa antes de registrar manutenções dela.");
        }
        ps.setLong(1, m.getTarefa().getId());
        ps.setString(2, m.getData().toString());
        definirDouble(ps, 3, m.getQuilometragem());
        ps.setDouble(4, m.getCusto());
        if (m.getPrestador() == null || m.getPrestador().getId() == null) {
            ps.setNull(5, Types.INTEGER);
        } else {
            ps.setLong(5, m.getPrestador().getId());
        }
        ps.setString(6, m.getObservacao());
    }
}
