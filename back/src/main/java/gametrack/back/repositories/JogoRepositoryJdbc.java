package gametrack.back.repositories;

import gametrack.back.config.Mensagens;
import gametrack.back.model.FiltroCatalogo;
import gametrack.back.model.Jogo;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de jogos do catálogo para MySQL.
 *
 * @see RF003
 * @see RF004
 * @see RF004.1
 * @see RF005
 * @see RF006
 * @see RNF003
 * @see RNF004
 */
public class JogoRepositoryJdbc implements JogoRepository {

    private static final String SQL_BASE_LISTAGEM =
            "SELECT id, titulo, genero, desenvolvedora, ano FROM Jogo WHERE 1 = 1";
    private static final String CLAUSULA_ORDEM_LIMITE = " ORDER BY titulo ASC LIMIT ?";
    private static final String SQL_INSERIR =
            "INSERT INTO Jogo (titulo, genero, desenvolvedora, ano) VALUES (?, ?, ?, ?)";
    private static final String SQL_BUSCAR_POR_ID = SQL_BASE_LISTAGEM + " AND id = ?";
    private static final String SQL_ATUALIZAR =
            "UPDATE Jogo SET titulo = ?, genero = ?, desenvolvedora = ?, ano = ? WHERE id = ?";
    private static final String SQL_EXCLUIR = "DELETE FROM Jogo WHERE id = ?";

    private final Connection conexao;

    /**
     * Constrói o repositório com uma conexão ativa com o banco.
     *
     * @param conexao conexão JDBC configurada
     */
    public JogoRepositoryJdbc(Connection conexao) {
        this.conexao = conexao;
    }

    /**
     * Executa a consulta filtrada no catálogo respeitando o timeout e o limite máximo de itens.
     *
     * @param filtro critérios da consulta; os nulos não filtram
     * @return lista de jogos encontrados
     */
    @Override
    public List<Jogo> listarComFiltros(FiltroCatalogo filtro) {
        ConsultaSql consulta = new ConsultaSql(SQL_BASE_LISTAGEM);
        consulta.filtrarPorTrecho("titulo", filtro.titulo());
        // Gênero e desenvolvedora vêm de listas de opções: a comparação é pelo valor inteiro,
        // para "Ação" não trazer "Simulação". O título continua sendo buscado por trecho.
        consulta.filtrarTextoIgual("genero", filtro.genero());
        consulta.filtrarTextoIgual("desenvolvedora", filtro.desenvolvedora());
        consulta.filtrarIgual("ano", filtro.ano());
        consulta.acrescentar(CLAUSULA_ORDEM_LIMITE, Mensagens.LIMITE_MAXIMO_CATALOGO);
        return consulta.consultar(conexao, JogoRepositoryJdbc::mapearJogo);
    }

    /**
     * Grava o jogo no catálogo.
     *
     * @param jogo jogo já validado
     */
    @Override
    public void inserir(Jogo jogo) {
        ConsultaSql.comValores(SQL_INSERIR, jogo.getTitulo(), jogo.getGenero(),
                jogo.getDesenvolvedora(), jogo.getAno()).executar(conexao);
    }

    /**
     * Busca o jogo no banco.
     *
     * @param id identificador do jogo
     * @return jogo encontrado ou vazio
     */
    @Override
    public Optional<Jogo> buscarPorId(int id) {
        return ConsultaSql.comValores(SQL_BUSCAR_POR_ID, id)
                .consultar(conexao, JogoRepositoryJdbc::mapearJogo).stream().findFirst();
    }

    /**
     * Atualiza o jogo no banco. O driver conta as linhas encontradas, então salvar os mesmos
     * dados também conta como atualização.
     *
     * @param jogo jogo já validado, com identificador
     * @return verdadeiro se o jogo existia
     */
    @Override
    public boolean atualizar(Jogo jogo) {
        return ConsultaSql.comValores(SQL_ATUALIZAR, jogo.getTitulo(), jogo.getGenero(),
                jogo.getDesenvolvedora(), jogo.getAno(), jogo.getId()).executar(conexao) > 0;
    }

    /**
     * Exclui o jogo do banco. A chave estrangeira impede excluir um jogo que está em alguma
     * biblioteca (RF006.1).
     *
     * @param id identificador do jogo
     * @return verdadeiro se o jogo existia
     */
    @Override
    public boolean excluir(int id) {
        return ConsultaSql.comValores(SQL_EXCLUIR, id).executar(conexao) > 0;
    }

    private static Jogo mapearJogo(ResultSet rs) throws SQLException {
        return new Jogo(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("genero"),
                rs.getString("desenvolvedora"),
                rs.getInt("ano"));
    }
}
