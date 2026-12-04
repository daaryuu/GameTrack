package gametrack.back.repositories;

import gametrack.back.config.Mensagens;
import gametrack.back.model.Categoria;
import gametrack.back.model.FiltroBiblioteca;
import gametrack.back.model.ItemBiblioteca;
import gametrack.back.model.Jogo;
import gametrack.back.model.Plataforma;
import gametrack.back.model.Status;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de itens para MySQL. As consultas juntam o item ao jogo
 * do catálogo e à categoria, quando houver.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011.1
 * @see RF012
 * @see RNF003
 * @see RNF004
 */
public class ItemRepositoryJdbc implements ItemRepository {

    private static final String SQL_BASE_CONSULTA =
            "SELECT i.id, i.usuario_id, i.plataforma, i.status, i.tempo_jogado_min, i.nota,"
                    + " i.review,"
                    + " j.id AS jogo_id, j.titulo, j.genero, j.desenvolvedora, j.ano,"
                    + " c.id AS categoria_id, c.nome AS categoria_nome,"
                    + " c.descricao AS categoria_descricao"
                    + " FROM ItemBiblioteca i JOIN Jogo j ON j.id = i.jogo_id"
                    + " LEFT JOIN Categoria c ON c.id = i.categoria_id WHERE 1 = 1";
    private static final String CLAUSULA_ORDEM_LIMITE =
            " ORDER BY j.titulo ASC, i.plataforma ASC LIMIT ?";
    private static final String SQL_BUSCAR_POR_ID = SQL_BASE_CONSULTA + " AND i.id = ?";
    private static final String SQL_EXISTE = "SELECT 1 FROM ItemBiblioteca"
            + " WHERE usuario_id = ? AND jogo_id = ? AND plataforma = ? LIMIT 1";
    private static final String SQL_EXISTE_POR_JOGO =
            "SELECT 1 FROM ItemBiblioteca WHERE jogo_id = ? LIMIT 1";
    private static final String SQL_INSERIR = "INSERT INTO ItemBiblioteca"
            + " (usuario_id, jogo_id, plataforma, status, tempo_jogado_min) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_ATUALIZAR =
            "UPDATE ItemBiblioteca SET status = ?, tempo_jogado_min = ?, categoria_id = ?,"
                    + " nota = ?, review = ?"
                    + " WHERE id = ?";
    private static final String SQL_EXCLUIR = "DELETE FROM ItemBiblioteca WHERE id = ?";

    private final Connection conexao;

    /**
     * Constrói o repositório com uma conexão ativa com o banco.
     *
     * @param conexao conexão JDBC configurada
     */
    public ItemRepositoryJdbc(Connection conexao) {
        this.conexao = conexao;
    }

    /**
     * Consulta os itens do usuário com os filtros, respeitando o limite de itens (RNF004).
     *
     * @param usuarioId dono dos itens
     * @param filtro critérios da consulta; os nulos não filtram
     * @return itens encontrados
     */
    @Override
    public List<ItemBiblioteca> listarPorUsuario(int usuarioId, FiltroBiblioteca filtro) {
        ConsultaSql consulta = new ConsultaSql(SQL_BASE_CONSULTA);
        consulta.filtrarIgual("i.usuario_id", usuarioId);
        consulta.filtrarIgual("i.plataforma", nome(filtro.plataforma()));
        // O gênero vem de uma lista de opções: a comparação é pelo valor inteiro.
        consulta.filtrarTextoIgual("j.genero", filtro.genero());
        consulta.filtrarIgual("i.status", nome(filtro.status()));
        consulta.filtrarIgual("i.categoria_id", filtro.categoriaId());
        consulta.acrescentar(CLAUSULA_ORDEM_LIMITE, Mensagens.LIMITE_MAXIMO_CATALOGO);
        return consulta.consultar(conexao, ItemRepositoryJdbc::mapearItem);
    }

    /**
     * Busca o item no banco.
     *
     * @param id identificador do item
     * @return item encontrado ou vazio
     */
    @Override
    public Optional<ItemBiblioteca> buscarPorId(int id) {
        return ConsultaSql.comValores(SQL_BUSCAR_POR_ID, id)
                .consultar(conexao, ItemRepositoryJdbc::mapearItem).stream().findFirst();
    }

    /**
     * Consulta se o usuário já tem o jogo na plataforma.
     *
     * @param usuarioId dono do item
     * @param jogoId jogo do catálogo
     * @param plataforma plataforma
     * @return verdadeiro se o item existir
     */
    @Override
    public boolean existe(int usuarioId, int jogoId, Plataforma plataforma) {
        return !ConsultaSql.comValores(SQL_EXISTE, usuarioId, jogoId, plataforma.name())
                .consultar(conexao, rs -> true).isEmpty();
    }

    /**
     * Consulta se algum item usa o jogo.
     *
     * @param jogoId jogo do catálogo
     * @return verdadeiro se houver ao menos um item com o jogo
     */
    @Override
    public boolean existePorJogo(int jogoId) {
        return !ConsultaSql.comValores(SQL_EXISTE_POR_JOGO, jogoId)
                .consultar(conexao, rs -> true).isEmpty();
    }

    /**
     * Grava o item.
     *
     * @param item item já validado
     */
    @Override
    public void inserir(ItemBiblioteca item) {
        ConsultaSql.comValores(SQL_INSERIR, item.getUsuarioId(), item.getJogo().getId(),
                item.getPlataforma().name(), item.getStatus().name(), item.getTempoJogadoMin())
                .executar(conexao);
    }

    /**
     * Grava o status, o tempo jogado, a categoria, a nota e a review. O driver conta as linhas
     * encontradas, então salvar os mesmos dados também conta como atualização.
     *
     * @param item item já validado, com identificador
     * @return verdadeiro se o item existia
     */
    @Override
    public boolean atualizar(ItemBiblioteca item) {
        Integer categoriaId = item.getCategoria() == null ? null : item.getCategoria().id();
        return ConsultaSql.comValores(SQL_ATUALIZAR, item.getStatus().name(),
                item.getTempoJogadoMin(), categoriaId, item.getNota(), item.getReview(),
                item.getId()).executar(conexao) > 0;
    }

    /**
     * Exclui o item do banco.
     *
     * @param id identificador do item
     * @return verdadeiro se o item existia
     */
    @Override
    public boolean excluir(int id) {
        return ConsultaSql.comValores(SQL_EXCLUIR, id).executar(conexao) > 0;
    }

    private static String nome(Enum<?> valor) {
        return valor == null ? null : valor.name();
    }

    private static ItemBiblioteca mapearItem(ResultSet rs) throws SQLException {
        Jogo jogo = new Jogo(rs.getInt("jogo_id"), rs.getString("titulo"),
                rs.getString("genero"), rs.getString("desenvolvedora"), rs.getInt("ano"));
        ItemBiblioteca item = new ItemBiblioteca(rs.getInt("id"), rs.getInt("usuario_id"), jogo);
        item.setPlataforma(Plataforma.valueOf(rs.getString("plataforma")));
        item.setStatus(Status.valueOf(rs.getString("status")));
        item.setTempoJogadoMin(rs.getInt("tempo_jogado_min"));
        item.setCategoria(lerCategoria(rs, item.getUsuarioId()));
        item.setNota(lerNota(rs));
        item.setReview(rs.getString("review"));
        return item;
    }

    /** Lê a categoria da linha; o LEFT JOIN traz a coluna nula quando o item não tem uma. */
    private static Categoria lerCategoria(ResultSet rs, int usuarioId) throws SQLException {
        int categoriaId = rs.getInt("categoria_id");
        if (rs.wasNull()) {
            return null;
        }
        return new Categoria(categoriaId, usuarioId, rs.getString("categoria_nome"),
                rs.getString("categoria_descricao"));
    }

    /** Lê a nota da linha; a coluna fica nula até o usuário escrever a review. */
    private static Integer lerNota(ResultSet rs) throws SQLException {
        int nota = rs.getInt("nota");
        return rs.wasNull() ? null : nota;
    }
}
