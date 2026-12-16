package com.zelo.persistencia;

import com.zelo.exception.PersistenciaException;
import com.zelo.model.Entidade;
import com.zelo.repository.Repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Base dos repositórios SQLite: implementa o contrato {@link Repositorio} (salvar, buscar, listar, remover).
 * Cada subclasse só diz o nome da tabela e como converter objeto <-> linha.
 *
 * "salvar" faz atualização se o id já existe e inserção se não (gerando o id novo).
 */
abstract class RepositorioJdbc<T extends Entidade> implements Repositorio<T> {

    protected final BancoDeDados banco;

    protected RepositorioJdbc(BancoDeDados banco) {
        this.banco = banco;
    }

    protected abstract String tabela();

    /** Converte a linha atual do ResultSet em objeto (não deve avançar o cursor). */
    protected abstract T mapear(ResultSet rs) throws SQLException;

    /** Atualiza a linha da entidade. Devolve quantas linhas foram afetadas (0 = não existia). */
    protected abstract int atualizar(Connection conexao, T entidade) throws SQLException;

    /** Insere a entidade; se ela não tem id, descobre o id gerado e o define nela. */
    protected abstract void inserir(Connection conexao, T entidade) throws SQLException;

    @Override
    public void salvar(T entidade) {
        try (Connection conexao = banco.abrir()) {
            if (entidade.getId() != null && atualizar(conexao, entidade) > 0) {
                return;
            }
            inserir(conexao, entidade);
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao salvar em " + tabela() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<T> buscarPorId(long id) {
        try (Connection conexao = banco.abrir();
             PreparedStatement ps = conexao.prepareStatement("SELECT * FROM " + tabela() + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao buscar em " + tabela() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<T> listarTodos() {
        List<T> lista = new ArrayList<>();
        try (Connection conexao = banco.abrir();
             PreparedStatement ps = conexao.prepareStatement("SELECT * FROM " + tabela() + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao listar " + tabela() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void remover(T entidade) {
        if (entidade.getId() == null) {
            return;
        }
        try (Connection conexao = banco.abrir();
             PreparedStatement ps = conexao.prepareStatement("DELETE FROM " + tabela() + " WHERE id = ?")) {
            ps.setLong(1, entidade.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao remover de " + tabela() + ": " + e.getMessage(), e);
        }
    }

    // ---------- Utilitários para as subclasses ----------

    /** Executa o INSERT e define o id gerado na entidade, se ela ainda não tinha. */
    protected static void executarInsercao(Connection conexao, PreparedStatement ps, Entidade entidade)
        throws SQLException {
        ps.executeUpdate();
        if (entidade.getId() == null) {
            // O driver SQLite não implementa getGeneratedKeys; last_insert_rowid() devolve o id da linha criada.
            try (Statement st = conexao.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    entidade.setId(rs.getLong(1));
                }
            }
        }
    }

    protected static void definirDouble(PreparedStatement ps, int indice, Double valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.REAL);
        } else {
            ps.setDouble(indice, valor);
        }
    }

    protected static Double lerDouble(ResultSet rs, String coluna) throws SQLException {
        double valor = rs.getDouble(coluna);
        return rs.wasNull() ? null : valor;
    }
}
