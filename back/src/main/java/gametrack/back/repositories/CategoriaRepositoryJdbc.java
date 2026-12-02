package gametrack.back.repositories;

import gametrack.back.config.Mensagens;
import gametrack.back.model.Categoria;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de categorias para MySQL. A comparação de nomes segue o
 * agrupamento do banco, que não diferencia maiúsculas.
 *
 * @see RF011
 * @see RF011.1
 * @see RNF003
 * @see RNF004
 */
public class CategoriaRepositoryJdbc implements CategoriaRepository {

    private static final String SQL_LISTAR = "SELECT id, usuario_id, nome FROM Categoria"
            + " WHERE usuario_id = ? ORDER BY nome ASC LIMIT ?";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, usuario_id, nome FROM Categoria WHERE id = ?";
    private static final String SQL_EXISTE_NOME =
            "SELECT 1 FROM Categoria WHERE usuario_id = ? AND nome = ? LIMIT 1";
    private static final String SQL_INSERIR =
            "INSERT INTO Categoria (usuario_id, nome) VALUES (?, ?)";

    private final Connection conexao;

    /**
     * Constrói o repositório com uma conexão ativa com o banco.
     *
     * @param conexao conexão JDBC configurada
     */
    public CategoriaRepositoryJdbc(Connection conexao) {
        this.conexao = conexao;
    }

    /**
     * Consulta as categorias do usuário, respeitando o limite de linhas (RNF004).
     *
     * @param usuarioId dono das categorias
     * @return categorias encontradas
     */
    @Override
    public List<Categoria> listarPorUsuario(int usuarioId) {
        return ConsultaSql.comValores(SQL_LISTAR, usuarioId, Mensagens.LIMITE_MAXIMO_CATALOGO)
                .consultar(conexao, CategoriaRepositoryJdbc::mapear);
    }

    /**
     * Busca a categoria no banco.
     *
     * @param id identificador da categoria
     * @return categoria encontrada ou vazio
     */
    @Override
    public Optional<Categoria> buscarPorId(int id) {
        return ConsultaSql.comValores(SQL_BUSCAR_POR_ID, id)
                .consultar(conexao, CategoriaRepositoryJdbc::mapear).stream().findFirst();
    }

    /**
     * Consulta se o usuário já tem uma categoria com o nome.
     *
     * @param usuarioId dono da categoria
     * @param nome nome procurado
     * @return verdadeiro se a categoria existir
     */
    @Override
    public boolean existeNome(int usuarioId, String nome) {
        return !ConsultaSql.comValores(SQL_EXISTE_NOME, usuarioId, nome)
                .consultar(conexao, rs -> true).isEmpty();
    }

    /**
     * Grava a categoria.
     *
     * @param categoria categoria já validada
     */
    @Override
    public void inserir(Categoria categoria) {
        ConsultaSql.comValores(SQL_INSERIR, categoria.usuarioId(), categoria.nome())
                .executar(conexao);
    }

    private static Categoria mapear(ResultSet rs) throws SQLException {
        return new Categoria(rs.getInt("id"), rs.getInt("usuario_id"), rs.getString("nome"));
    }
}
