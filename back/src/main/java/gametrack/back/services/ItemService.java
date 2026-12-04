package gametrack.back.services;

import gametrack.back.config.Mensagens;
import gametrack.back.model.AlteracaoItemDTO;
import gametrack.back.model.AplicacaoCategoriaDTO;
import gametrack.back.model.Categoria;
import gametrack.back.model.FiltroBiblioteca;
import gametrack.back.model.FiltroItemDTO;
import gametrack.back.model.ItemBiblioteca;
import gametrack.back.model.ItemDTO;
import gametrack.back.model.Jogo;
import gametrack.back.model.NovoItemDTO;
import gametrack.back.model.Plataforma;
import gametrack.back.model.ReviewDTO;
import gametrack.back.model.Status;
import gametrack.back.repositories.CategoriaRepository;
import gametrack.back.repositories.ItemRepository;
import gametrack.back.repositories.JogoRepository;
import gametrack.back.seguranca.AutenticacaoException;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Implementa as regras de negócio da biblioteca. Cada usuário só vê e altera os próprios
 * itens; o item de outro usuário é tratado como inexistente, para não revelar que ele existe.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011.1
 * @see RF012
 */
public class ItemService {

    private final ItemRepository itemRepository;
    private final JogoRepository jogoRepository;
    private final CategoriaRepository categoriaRepository;

    /**
     * Constrói o serviço injetando os repositórios.
     *
     * @param itemRepository repositório dos itens
     * @param jogoRepository repositório do catálogo, para conferir o jogo escolhido
     * @param categoriaRepository repositório das categorias, para conferir a escolhida
     */
    public ItemService(ItemRepository itemRepository, JogoRepository jogoRepository,
            CategoriaRepository categoriaRepository) {
        this.itemRepository = itemRepository;
        this.jogoRepository = jogoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    /**
     * Lista os itens da biblioteca do usuário que atendem aos filtros.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param filtro filtros de plataforma, gênero, status e categoria; nulo lista tudo
     * @return itens encontrados, com os dados do jogo
     * @throws AutenticacaoException se não houver usuário autenticado
     * @throws NegocioException se a plataforma ou o status do filtro não existirem, ou se a
     *     categoria não for numérica
     */
    public List<ItemDTO> listar(Integer usuarioId, FiltroItemDTO filtro) {
        int dono = UsuarioAutenticado.exigir(usuarioId);
        FiltroItemDTO recebido = filtro != null
                ? filtro
                : new FiltroItemDTO(null, null, null, null);
        FiltroBiblioteca criterios = new FiltroBiblioteca(
                converterOpcional(recebido.plataforma(), this::plataforma),
                recebido.genero(),
                converterOpcional(recebido.status(), this::status),
                converterOpcional(recebido.categoria(), this::idCategoria));
        return itemRepository.listarPorUsuario(dono, criterios).stream()
                .map(ItemDTO::deEntidade).toList();
    }

    /**
     * Busca um item da biblioteca do usuário.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param itemId identificador do item
     * @return item com os dados do jogo
     * @throws AutenticacaoException se não houver usuário autenticado
     * @throws NaoEncontradoException se o item não existir ou for de outro usuário
     */
    public ItemDTO buscarPorId(Integer usuarioId, int itemId) {
        return ItemDTO.deEntidade(buscarDoDono(UsuarioAutenticado.exigir(usuarioId), itemId));
    }

    /**
     * Cadastra um jogo do catálogo na biblioteca do usuário, com o status Backlog.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param dados jogo e plataforma
     * @throws AutenticacaoException se não houver usuário autenticado
     * @throws NegocioException se faltar o jogo ou a plataforma, ou se o item já existir
     * @throws NaoEncontradoException se o jogo não estiver no catálogo
     */
    public void cadastrar(Integer usuarioId, NovoItemDTO dados) {
        int dono = UsuarioAutenticado.exigir(usuarioId);
        if (dados == null || dados.jogoId() == null) {
            throw new NegocioException(Mensagens.ITEM_SEM_JOGO);
        }
        Plataforma plataforma = plataformaObrigatoria(dados.plataforma());
        Jogo jogo = jogoRepository.buscarPorId(dados.jogoId())
                .orElseThrow(() -> new NaoEncontradoException(Mensagens.JOGO_NAO_ENCONTRADO));
        if (itemRepository.existe(dono, jogo.getId(), plataforma)) {
            throw new NegocioException(Mensagens.ITEM_DUPLICADO);
        }
        ItemBiblioteca item = new ItemBiblioteca(null, dono, jogo);
        item.setPlataforma(plataforma);
        itemRepository.inserir(item);
    }

    /**
     * Altera o status do item e soma os minutos da sessão ao tempo jogado.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param itemId identificador do item
     * @param dados novo status e minutos jogados na sessão; ao menos um é obrigatório
     * @throws AutenticacaoException se não houver usuário autenticado
     * @throws NegocioException se nada for informado, o status não existir ou os minutos
     *     estiverem fora do limite
     * @throws NaoEncontradoException se o item não existir ou for de outro usuário
     */
    public void alterar(Integer usuarioId, int itemId, AlteracaoItemDTO dados) {
        int dono = UsuarioAutenticado.exigir(usuarioId);
        if (dados == null || (eVazio(dados.status()) && dados.minutos() == null)) {
            throw new NegocioException(Mensagens.ALTERACAO_VAZIA);
        }
        Status novoStatus = converterOpcional(dados.status(), this::status);
        int minutos = minutosDaSessao(dados.minutos());
        ItemBiblioteca item = buscarDoDono(dono, itemId);
        if (novoStatus != null) {
            item.setStatus(novoStatus);
        }
        item.setTempoJogadoMin(item.getTempoJogadoMin() + minutos);
        if (!itemRepository.atualizar(item)) {
            throw itemNaoEncontrado();
        }
    }

    /**
     * Exclui um item da biblioteca do usuário. O jogo continua no catálogo.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param itemId identificador do item
     * @throws AutenticacaoException se não houver usuário autenticado
     * @throws NaoEncontradoException se o item não existir ou for de outro usuário
     */
    public void excluir(Integer usuarioId, int itemId) {
        buscarDoDono(UsuarioAutenticado.exigir(usuarioId), itemId);
        if (!itemRepository.excluir(itemId)) {
            throw itemNaoEncontrado();
        }
    }

    /**
     * Aplica uma categoria do usuário a um item da sua biblioteca, ou tira a categoria do item.
     * A categoria de outro usuário é tratada como inexistente.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param itemId identificador do item
     * @param dados categoria escolhida; categoria nula tira a categoria do item
     * @throws AutenticacaoException se não houver usuário autenticado
     * @throws NegocioException se o corpo da requisição faltar
     * @throws NaoEncontradoException se o item ou a categoria não existirem ou forem de
     *     outro usuário
     */
    public void aplicarCategoria(Integer usuarioId, int itemId, AplicacaoCategoriaDTO dados) {
        int dono = UsuarioAutenticado.exigir(usuarioId);
        if (dados == null) {
            throw new NegocioException(Mensagens.CORPO_INVALIDO);
        }
        ItemBiblioteca item = buscarDoDono(dono, itemId);
        item.setCategoria(dados.categoriaId() == null
                ? null
                : categoriaDoDono(dono, dados.categoriaId()));
        if (!itemRepository.atualizar(item)) {
            throw itemNaoEncontrado();
        }
    }

    /**
     * Grava a review e a nota de um item concluído ou platinado da biblioteca do usuário.
     * Escrever de novo substitui a review anterior.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param itemId identificador do item
     * @param dados nota de 1 a 5 estrelas e texto da review
     * @throws AutenticacaoException se não houver usuário autenticado
     * @throws NegocioException se o corpo faltar, o item não estiver concluído nem platinado,
     *     a nota estiver fora de 1 a 5 ou a review estiver vazia ou longa demais
     * @throws NaoEncontradoException se o item não existir ou for de outro usuário
     */
    public void escreverReview(Integer usuarioId, int itemId, ReviewDTO dados) {
        int dono = UsuarioAutenticado.exigir(usuarioId);
        if (dados == null) {
            throw new NegocioException(Mensagens.CORPO_INVALIDO);
        }
        ItemBiblioteca item = buscarDoDono(dono, itemId);
        if (!item.getStatus().permiteReview()) {
            throw new NegocioException(Mensagens.REVIEW_ITEM_NAO_CONCLUIDO);
        }
        item.setNota(validarNota(dados.nota()));
        item.setReview(validarReview(dados.review()));
        if (!itemRepository.atualizar(item)) {
            throw itemNaoEncontrado();
        }
    }

    private int validarNota(Integer nota) {
        if (nota == null || nota < Mensagens.NOTA_MINIMA || nota > Mensagens.NOTA_MAXIMA) {
            throw new NegocioException(Mensagens.REVIEW_NOTA_INVALIDA);
        }
        return nota;
    }

    private String validarReview(String review) {
        if (eVazio(review)) {
            throw new NegocioException(Mensagens.REVIEW_NAO_INFORMADA);
        }
        String texto = review.trim();
        if (texto.length() > Mensagens.TAMANHO_MAXIMO_REVIEW) {
            throw new NegocioException(Mensagens.REVIEW_LONGA);
        }
        return texto;
    }

    private Categoria categoriaDoDono(int dono, int categoriaId) {
        return categoriaRepository.buscarPorId(categoriaId)
                .filter(categoria -> categoria.usuarioId() == dono)
                .orElseThrow(() -> new NaoEncontradoException(
                        Mensagens.CATEGORIA_NAO_ENCONTRADA));
    }

    private ItemBiblioteca buscarDoDono(int dono, int itemId) {
        return itemRepository.buscarPorId(itemId)
                .filter(item -> item.getUsuarioId() == dono)
                .orElseThrow(this::itemNaoEncontrado);
    }

    private Plataforma plataformaObrigatoria(String nome) {
        if (eVazio(nome)) {
            throw new NegocioException(Mensagens.ITEM_SEM_PLATAFORMA);
        }
        return plataforma(nome);
    }

    private int minutosDaSessao(Integer minutos) {
        if (minutos == null) {
            return 0;
        }
        if (minutos < 0 || minutos > Mensagens.MINUTOS_MAXIMOS_SESSAO) {
            throw new NegocioException(Mensagens.TEMPO_INVALIDO);
        }
        return minutos;
    }

    private Plataforma plataforma(String nome) {
        return converter(nome, Plataforma::valueOf, Mensagens.PLATAFORMA_INVALIDA);
    }

    private Status status(String nome) {
        return converter(nome, Status::valueOf, Mensagens.STATUS_INVALIDO);
    }

    private Integer idCategoria(String texto) {
        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            throw new NegocioException(Mensagens.CATEGORIA_FILTRO_INVALIDA);
        }
    }

    private <T> T converterOpcional(String nome, Function<String, T> conversao) {
        return eVazio(nome) ? null : conversao.apply(nome);
    }

    private <T> T converter(String nome, Function<String, T> conversao, String mensagem) {
        try {
            return conversao.apply(nome.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new NegocioException(mensagem);
        }
    }

    private boolean eVazio(String texto) {
        return texto == null || texto.isBlank();
    }

    private NaoEncontradoException itemNaoEncontrado() {
        return new NaoEncontradoException(Mensagens.ITEM_NAO_ENCONTRADO);
    }
}
