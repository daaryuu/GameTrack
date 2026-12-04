package gametrack.back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gametrack.back.config.Mensagens;
import gametrack.back.model.AlteracaoItemDTO;
import gametrack.back.model.AplicacaoCategoriaDTO;
import gametrack.back.model.Categoria;
import gametrack.back.model.CategoriaDTO;
import gametrack.back.model.FiltroBiblioteca;
import gametrack.back.model.FiltroItemDTO;
import gametrack.back.model.ItemBiblioteca;
import gametrack.back.model.ItemDTO;
import gametrack.back.model.Jogo;
import gametrack.back.model.NovoItemDTO;
import gametrack.back.model.Plataforma;
import gametrack.back.model.ReviewDTO;
import gametrack.back.model.Status;
import gametrack.back.repositories.CategoriaRepositoryFalso;
import gametrack.back.repositories.ItemRepositoryFalso;
import gametrack.back.repositories.JogoRepositoryFalso;
import gametrack.back.seguranca.AutenticacaoException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Testes unitários das regras da biblioteca do usuário.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011.1
 * @see RF012
 */
class ItemServiceTest {

    private static final int DONO = 7;
    private static final int OUTRO_USUARIO = 8;
    private static final Jogo HADES = new Jogo(3, "Hades", "Roguelike", "Supergiant", 2020);

    private final ItemRepositoryFalso itens = new ItemRepositoryFalso();
    private final JogoRepositoryFalso jogos = new JogoRepositoryFalso(filtro -> List.of());
    private final CategoriaRepositoryFalso categorias = new CategoriaRepositoryFalso();
    private final ItemService service = new ItemService(itens, jogos, categorias);

    @BeforeEach
    void cadastrarJogoNoCatalogo() {
        jogos.definirGravado(HADES);
    }

    @Test
    void deveCadastrarItemComStatusBacklogESemTempo() {
        service.cadastrar(DONO, new NovoItemDTO(3, " pc "));

        ItemBiblioteca item = itens.itens().get(0);
        assertEquals(DONO, item.getUsuarioId());
        assertEquals("Hades", item.getJogo().getTitulo());
        assertEquals(Plataforma.PC, item.getPlataforma());
        assertEquals(Status.BACKLOG, item.getStatus());
        assertEquals(0, item.getTempoJogadoMin());
    }

    @Test
    void deveExigirJogoEPlataformaValidos() {
        conferirRecusa(() -> service.cadastrar(DONO, null), Mensagens.ITEM_SEM_JOGO);
        conferirRecusa(() -> service.cadastrar(DONO, new NovoItemDTO(null, "PC")),
                Mensagens.ITEM_SEM_JOGO);
        conferirRecusa(() -> service.cadastrar(DONO, new NovoItemDTO(3, " ")),
                Mensagens.ITEM_SEM_PLATAFORMA);
        conferirRecusa(() -> service.cadastrar(DONO, new NovoItemDTO(3, "XBOX")),
                Mensagens.PLATAFORMA_INVALIDA);
        assertThrows(NaoEncontradoException.class,
                () -> service.cadastrar(DONO, new NovoItemDTO(99, "PC")));
        assertTrue(itens.itens().isEmpty());
    }

    @Test
    void devePermitirOMesmoJogoSoEmOutraPlataforma() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));

        conferirRecusa(() -> service.cadastrar(DONO, new NovoItemDTO(3, "PC")),
                Mensagens.ITEM_DUPLICADO);
        service.cadastrar(DONO, new NovoItemDTO(3, "PLAYSTATION"));
        service.cadastrar(OUTRO_USUARIO, new NovoItemDTO(3, "PC"));
        assertEquals(3, itens.itens().size());
    }

    @Test
    void deveListarSoOsItensDoUsuarioComOsFiltros() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));
        service.cadastrar(DONO, new NovoItemDTO(3, "NINTENDO"));
        service.cadastrar(OUTRO_USUARIO, new NovoItemDTO(3, "PC"));

        assertEquals(2, service.listar(DONO, null).size());
        List<ItemDTO> noPc = service.listar(DONO,
                new FiltroItemDTO("pc", " RPG ", "backlog", null));
        assertEquals(1, noPc.size());
        assertEquals("Hades", noPc.get(0).jogo().titulo());
        assertEquals(new FiltroBiblioteca(Plataforma.PC, " RPG ", Status.BACKLOG, null),
                itens.ultimoFiltro());
        conferirRecusa(() -> service.listar(DONO, new FiltroItemDTO("XBOX", null, null, null)),
                Mensagens.PLATAFORMA_INVALIDA);
        conferirRecusa(() -> service.listar(DONO,
                new FiltroItemDTO(null, null, "ZERADO", null)), Mensagens.STATUS_INVALIDO);
    }

    @Test
    void deveFiltrarOsItensPelaCategoria() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));
        service.cadastrar(DONO, new NovoItemDTO(3, "NINTENDO"));
        categorias.inserir(new Categoria(null, DONO, "Coop", null));
        service.aplicarCategoria(DONO, 2, new AplicacaoCategoriaDTO(1));

        List<ItemDTO> naCategoria = service.listar(DONO,
                new FiltroItemDTO(null, null, null, " 1 "));

        assertEquals(1, naCategoria.size());
        assertEquals(Plataforma.NINTENDO, naCategoria.get(0).plataforma());
        assertEquals(1, itens.ultimoFiltro().categoriaId());
        conferirRecusa(() -> service.listar(DONO, new FiltroItemDTO(null, null, null, "coop")),
                Mensagens.CATEGORIA_FILTRO_INVALIDA);
    }

    @Test
    void deveSomarOTempoJogadoEAlterarOStatus() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));

        service.alterar(DONO, 1, new AlteracaoItemDTO("sendo_jogado", 90));
        service.alterar(DONO, 1, new AlteracaoItemDTO(null, 30));
        service.alterar(DONO, 1, new AlteracaoItemDTO("CONCLUIDO", null));

        ItemDTO item = service.buscarPorId(DONO, 1);
        assertEquals(Status.CONCLUIDO, item.status());
        assertEquals(120, item.tempoJogadoMin());
    }

    @Test
    void deveRecusarAlteracaoVaziaOuForaDosLimites() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));

        conferirRecusa(() -> service.alterar(DONO, 1, null), Mensagens.ALTERACAO_VAZIA);
        conferirRecusa(() -> service.alterar(DONO, 1, new AlteracaoItemDTO(" ", null)),
                Mensagens.ALTERACAO_VAZIA);
        conferirRecusa(() -> service.alterar(DONO, 1, new AlteracaoItemDTO(null, -1)),
                Mensagens.TEMPO_INVALIDO);
        conferirRecusa(() -> service.alterar(DONO, 1, new AlteracaoItemDTO(null, 1441)),
                Mensagens.TEMPO_INVALIDO);
        conferirRecusa(() -> service.alterar(DONO, 1, new AlteracaoItemDTO("ZERADO", 10)),
                Mensagens.STATUS_INVALIDO);
        service.alterar(DONO, 1, new AlteracaoItemDTO(null, 1440));
        assertEquals(1440, service.buscarPorId(DONO, 1).tempoJogadoMin());
    }

    @Test
    void deveTratarItemDeOutroUsuarioComoInexistente() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));

        assertThrows(NaoEncontradoException.class, () -> service.buscarPorId(OUTRO_USUARIO, 1));
        assertThrows(NaoEncontradoException.class,
                () -> service.alterar(OUTRO_USUARIO, 1, new AlteracaoItemDTO("CONCLUIDO", 5)));
        assertThrows(NaoEncontradoException.class, () -> service.excluir(OUTRO_USUARIO, 1));
        assertEquals(Status.BACKLOG, service.buscarPorId(DONO, 1).status());
        assertEquals(1, itens.itens().size());
    }

    @Test
    void deveExcluirSoOItemEManterOJogoNoCatalogo() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));

        service.excluir(DONO, 1);

        assertTrue(itens.itens().isEmpty());
        assertTrue(jogos.buscarPorId(3).isPresent());
        assertThrows(NaoEncontradoException.class, () -> service.excluir(DONO, 1));
    }

    @Test
    void deveAplicarETirarACategoriaDoItem() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));
        categorias.inserir(new Categoria(null, DONO, "Coop", "Com amigos"));

        service.aplicarCategoria(DONO, 1, new AplicacaoCategoriaDTO(1));
        assertEquals(new CategoriaDTO(1, "Coop", "Com amigos"),
                service.buscarPorId(DONO, 1).categoria());

        service.aplicarCategoria(DONO, 1, new AplicacaoCategoriaDTO(null));
        assertNull(service.buscarPorId(DONO, 1).categoria());
    }

    @Test
    void deveAplicarSoCategoriaDoDonoDoItem() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));
        categorias.inserir(new Categoria(null, OUTRO_USUARIO, "Coop", null));

        NaoEncontradoException erro = assertThrows(NaoEncontradoException.class,
                () -> service.aplicarCategoria(DONO, 1, new AplicacaoCategoriaDTO(1)));
        assertEquals(Mensagens.CATEGORIA_NAO_ENCONTRADA, erro.getMessage());
        assertThrows(NaoEncontradoException.class,
                () -> service.aplicarCategoria(DONO, 1, new AplicacaoCategoriaDTO(99)));
        assertThrows(NaoEncontradoException.class, () -> service.aplicarCategoria(
                OUTRO_USUARIO, 1, new AplicacaoCategoriaDTO(1)));
        conferirRecusa(() -> service.aplicarCategoria(DONO, 1, null), Mensagens.CORPO_INVALIDO);
        assertNull(service.buscarPorId(DONO, 1).categoria());
    }

    @Test
    void deveEscreverEReescreverAReviewDeItemConcluido() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));
        service.alterar(DONO, 1, new AlteracaoItemDTO("CONCLUIDO", null));

        service.escreverReview(DONO, 1, new ReviewDTO(4, "  Combate ágil.  "));
        ItemDTO item = service.buscarPorId(DONO, 1);
        assertEquals(4, item.nota());
        assertEquals("Combate ágil.", item.review());

        service.escreverReview(DONO, 1, new ReviewDTO(5, "Melhor na segunda vez."));
        assertEquals(5, service.buscarPorId(DONO, 1).nota());
        service.alterar(DONO, 1, new AlteracaoItemDTO("PLATINADO", null));
        assertEquals("Melhor na segunda vez.", service.buscarPorId(DONO, 1).review());
    }

    @Test
    void deveEscreverEAlterarAReviewDeItemPlatinado() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));
        service.alterar(DONO, 1, new AlteracaoItemDTO("PLATINADO", null));

        service.escreverReview(DONO, 1, new ReviewDTO(4, "Platinei."));
        service.escreverReview(DONO, 1, new ReviewDTO(5, "Valeu cada troféu."));

        ItemDTO item = service.buscarPorId(DONO, 1);
        assertEquals(5, item.nota());
        assertEquals("Valeu cada troféu.", item.review());
    }

    @Test
    void deveRecusarReviewDeItemNaoConcluido() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));

        for (String status : List.of("BACKLOG", "SENDO_JOGADO", "ABANDONADO")) {
            service.alterar(DONO, 1, new AlteracaoItemDTO(status, null));
            conferirRecusa(() -> service.escreverReview(DONO, 1, new ReviewDTO(4, "Bom.")),
                    Mensagens.REVIEW_ITEM_NAO_CONCLUIDO);
        }
        assertNull(service.buscarPorId(DONO, 1).review());
    }

    @Test
    void deveExigirNotaDe1A5EReviewValida() {
        service.cadastrar(DONO, new NovoItemDTO(3, "PC"));
        service.alterar(DONO, 1, new AlteracaoItemDTO("CONCLUIDO", null));

        for (Integer nota : Arrays.asList(null, 0, 6, -1)) {
            conferirRecusa(() -> service.escreverReview(DONO, 1, new ReviewDTO(nota, "Bom.")),
                    Mensagens.REVIEW_NOTA_INVALIDA);
        }
        conferirRecusa(() -> service.escreverReview(DONO, 1, new ReviewDTO(3, "  ")),
                Mensagens.REVIEW_NAO_INFORMADA);
        conferirRecusa(() -> service.escreverReview(DONO, 1, new ReviewDTO(3, "x".repeat(2001))),
                Mensagens.REVIEW_LONGA);
        conferirRecusa(() -> service.escreverReview(DONO, 1, null), Mensagens.CORPO_INVALIDO);
        service.escreverReview(DONO, 1, new ReviewDTO(1, "x".repeat(2000)));
        assertEquals(1, service.buscarPorId(DONO, 1).nota());
        assertThrows(NaoEncontradoException.class, () -> service.escreverReview(
                OUTRO_USUARIO, 1, new ReviewDTO(5, "Bom.")));
    }

    @Test
    void deveExigirUsuarioAutenticado() {
        assertThrows(AutenticacaoException.class, () -> service.listar(null, null));
        assertThrows(AutenticacaoException.class,
                () -> service.escreverReview(null, 1, new ReviewDTO(5, "Bom.")));
        assertThrows(AutenticacaoException.class,
                () -> service.aplicarCategoria(null, 1, new AplicacaoCategoriaDTO(null)));
        assertThrows(AutenticacaoException.class,
                () -> service.cadastrar(0, new NovoItemDTO(3, "PC")));
    }

    private void conferirRecusa(Executable acao, String mensagem) {
        assertEquals(mensagem, assertThrows(NegocioException.class, acao).getMessage());
    }
}
