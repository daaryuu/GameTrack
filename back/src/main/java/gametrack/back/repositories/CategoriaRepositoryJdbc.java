package gametrack.back.repositories;

import gametrack.back.config.Mensagens;
import gametrack.back.model.Categoria;
import gametrack.back.model.ResumoCategoria;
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

    private static final String SQL_BASE_LISTA =
            "SELECT c.id, c.usuario_id, c.nome, c.descricao, COUNT(i.id) AS jogos"
                    + " FROM Categoria c LEFT JOIN ItemBiblioteca i ON i.categoria_id = c.id"
                    + " WHERE 1 = 1";
    private static final String CLAUSULA_GRUPO_ORDEM_LIMITE =
            " GROUP BY c.id, c.usuario_id, c.nome, c.descricao ORDER BY c.nome ASC LIMIT ?";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, usuario_id, nome, descricao FROM Categoria WHERE id = ?";
    private static final String SQL_EXISTE_NOME =
            "SELECT 1 FROM Categoria WHERE usuario_id = ? AND nome = ? LIMIT 1";
    private static final String SQL_INSERIR =
            "INSERT INTO Categoria (usuario_id, nome, descricao) VALUES (?, ?, ?)";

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
     * Consulta as categorias do usuário e conta os itens de cada uma, respeitando o limite de
     * linhas (RNF004).
     *
     * @param usuarioId dono das categorias
     * @param nome trecho do nome; nulo ou vazio não filtra
     * @return categorias encontradas
     */
    @Override
    public List<ResumoCategoria> listarPorUsuario(int usuarioId, String nome) {
        ConsultaSql consulta = new ConsultaSql(SQL_BASE_LISTA);
        consulta.filtrarIgual("c.usuario_id", usuarioId);
        consulta.filtrarPorTrecho("c.nome", nome);
        consulta.acrescentar(CLAUSULA_GRUPO_ORDEM_LIMITE, Mensagens.LIMITE_MAXIMO_CATALOGO);
        return consulta.consultar(conexao,
                rs -> new ResumoCategoria(mapear(rs), rs.getInt("jogos")));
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
        ConsultaSql.comValores(SQL_INSERIR, categoria.usuarioId(), categoria.nome(),
                categoria.descricao()).executar(conexao);
    }

    private static Categoria mapear(ResultSet rs) throws SQLException {
        return new Categoria(rs.getInt("id"), rs.getInt("usuario_id"), rs.getString("nome"),
                rs.getString("descricao"));
    }
}
