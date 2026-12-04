package gametrack.back.repositories;

import gametrack.back.config.Mensagens;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Monta e executa um comando SQL. Os valores ficam em parâmetros, na mesma ordem dos
 * {@code ?}, e nunca entram no texto do SQL (regra C9); os nomes de coluna vêm só do código.
 * Toda execução respeita o tempo limite do banco (RNF003) e converte as falhas em
 * {@link PersistenciaException}.
 */
final class ConsultaSql {

    /** Código do MySQL para violação de chave única (ER_DUP_ENTRY). */
    private static final int ERRO_CHAVE_DUPLICADA = 1062;

    private final StringBuilder sql;
    private final List<Object> parametros = new ArrayList<>();

    ConsultaSql(String base) {
        this.sql = new StringBuilder(base);
    }

    /** Cria um comando fixo com os seus valores. */
    static ConsultaSql comValores(String sql, Object... valores) {
        ConsultaSql consulta = new ConsultaSql("");
        consulta.acrescentar(sql, valores);
        return consulta;
    }

    /** Filtra pela coluna que contém o trecho, sem diferenciar maiúsculas; vazio não filtra. */
    void filtrarPorTrecho(String coluna, String trecho) {
        if (trecho != null && !trecho.isBlank()) {
            sql.append(" AND LOWER(").append(coluna).append(") LIKE LOWER(?)");
            parametros.add("%" + trecho.trim() + "%");
        }
    }

    /**
     * Filtra pela coluna igual ao texto inteiro, sem os espaços das pontas; vazio não filtra.
     * Segue o agrupamento do banco, que não diferencia maiúsculas nem acentos.
     */
    void filtrarTextoIgual(String coluna, String texto) {
        if (texto != null && !texto.isBlank()) {
            filtrarIgual(coluna, texto.trim());
        }
    }

    /** Filtra pela coluna igual ao valor; nulo não filtra. */
    void filtrarIgual(String coluna, Object valor) {
        if (valor != null) {
            sql.append(" AND ").append(coluna).append(" = ?");
            parametros.add(valor);
        }
    }

    /** Acrescenta um trecho com os seus valores; um valor nulo é gravado como NULL. */
    void acrescentar(String trecho, Object... valores) {
        sql.append(trecho);
        parametros.addAll(Arrays.asList(valores));
    }

    /** Executa a consulta e converte cada linha com o leitor. */
    <T> List<T> consultar(Connection conexao, LeitorDeLinha<T> leitor) {
        try (PreparedStatement stmt = preparar(conexao); ResultSet rs = stmt.executeQuery()) {
            List<T> linhas = new ArrayList<>();
            while (rs.next()) {
                linhas.add(leitor.ler(rs));
            }
            return linhas;
        } catch (SQLException e) {
            throw new PersistenciaException(e);
        }
    }

    /** Executa um comando de gravação e devolve quantas linhas ele encontrou. */
    int executar(Connection conexao) {
        try (PreparedStatement stmt = preparar(conexao)) {
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw converterFalha(e);
        }
    }

    /**
     * Converte a falha de uma gravação, separando a violação de chave única, que o service
     * transforma em mensagem para o usuário.
     */
    static PersistenciaException converterFalha(SQLException erro) {
        return erro.getErrorCode() == ERRO_CHAVE_DUPLICADA
                ? new RegistroDuplicadoException(erro)
                : new PersistenciaException(erro);
    }

    private PreparedStatement preparar(Connection conexao) throws SQLException {
        PreparedStatement stmt = conexao.prepareStatement(sql.toString());
        try {
            stmt.setQueryTimeout(Mensagens.TIMEOUT_BANCO_SEGUNDOS);
            for (int i = 0; i < parametros.size(); i++) {
                stmt.setObject(i + 1, parametros.get(i));
            }
            return stmt;
        } catch (SQLException e) {
            // Quem chama só fecha o comando que recebe; aqui ele ainda não foi entregue.
            stmt.close();
            throw e;
        }
    }

    /** Converte a linha atual de um resultado. */
    @FunctionalInterface
    interface LeitorDeLinha<T> {

        T ler(ResultSet rs) throws SQLException;
    }
}
