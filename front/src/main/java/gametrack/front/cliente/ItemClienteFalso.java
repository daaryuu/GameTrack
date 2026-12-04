package gametrack.front.cliente;

import gametrack.front.dto.AlteracaoItemDTO;
import gametrack.front.dto.CategoriaDTO;
import gametrack.front.dto.FiltroItemDTO;
import gametrack.front.dto.ItemDTO;
import gametrack.front.dto.JogoDTO;
import gametrack.front.dto.NovoItemDTO;
import gametrack.front.dto.ReviewDTO;
import gametrack.front.dto.Status;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementação de {@link ItemCliente} que guarda os itens em memória e imita as respostas do
 * servidor. Serve para desenvolver e testar as telas sem o servidor. Como não há sessão, todos
 * os itens pertencem a quem estiver usando o programa, e somem ao fechá-lo.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011.1
 * @see RF012
 */
public class ItemClienteFalso implements ItemCliente {

    private static final int MINUTOS_MAXIMOS_SESSAO = 1440;
    private static final int NOTA_MINIMA = 1;
    private static final int NOTA_MAXIMA = 5;

    private final JogoCliente catalogo;
    private final CategoriaClienteFalso categorias;
    private final Map<Integer, ItemDTO> itens = new LinkedHashMap<>();
    private int proximoId = 1;

    /**
     * Cria o cliente, que busca os jogos no catálogo e as categorias nas do usuário.
     *
     * @param catalogo catálogo de onde vêm os jogos dos itens
     * @param categorias categorias que podem ser aplicadas aos itens
     */
    public ItemClienteFalso(JogoCliente catalogo, CategoriaClienteFalso categorias) {
        this.catalogo = catalogo;
        this.categorias = categorias;
    }

    @Override
    public synchronized List<ItemDTO> listar(FiltroItemDTO filtro) {
        return itens.values().stream()
                .filter(item -> filtro.plataforma() == null
                        || item.plataforma() == filtro.plataforma())
                .filter(item -> filtro.status() == null || item.status() == filtro.status())
                .filter(item -> filtro.genero() == null
                        || item.jogo().genero().equalsIgnoreCase(filtro.genero()))
                .filter(item -> filtro.categoriaId() == null
                        || filtro.categoriaId().equals(idDaCategoria(item)))
                .sorted(Comparator.comparing((ItemDTO item) -> item.jogo().titulo()))
                .toList();
    }

    @Override
    public synchronized ItemDTO buscarPorId(int id) {
        ItemDTO item = itens.get(id);
        if (item == null) {
            throw new ErroServidorException("Item não encontrado!");
        }
        return item;
    }

    @Override
    public synchronized void cadastrar(NovoItemDTO dados) {
        if (dados.jogoId() == null) {
            throw new ErroServidorException("Escolha um jogo do catálogo!");
        }
        if (dados.plataforma() == null) {
            throw new ErroServidorException("Informe a plataforma!");
        }
        JogoDTO jogo = catalogo.buscarPorId(dados.jogoId());
        boolean repetido = itens.values().stream().anyMatch(item ->
                item.jogo().id().equals(jogo.id()) && item.plataforma() == dados.plataforma());
        if (repetido) {
            throw new ErroServidorException(
                    "Este jogo já está na sua biblioteca nessa plataforma!");
        }
        int id = proximoId++;
        itens.put(id, new ItemDTO(id, jogo, dados.plataforma(), Status.BACKLOG, 0, null,
                null, null));
    }

    @Override
    public synchronized void alterar(int id, AlteracaoItemDTO dados) {
        ItemDTO atual = buscarPorId(id);
        int minutos = dados.minutos() == null ? 0 : dados.minutos();
        if (minutos < 0 || minutos > MINUTOS_MAXIMOS_SESSAO) {
            throw new ErroServidorException(
                    "O tempo jogado na sessão deve ser de 0 a 1440 minutos!");
        }
        Status status = dados.status() == null ? atual.status() : dados.status();
        itens.put(id, new ItemDTO(id, atual.jogo(), atual.plataforma(), status,
                atual.tempoJogadoMin() + minutos, atual.categoria(), atual.nota(), atual.review()));
    }

    @Override
    public synchronized void aplicarCategoria(int id, Integer categoriaId) {
        ItemDTO atual = buscarPorId(id);
        CategoriaDTO categoria = categoriaId == null ? null : categorias.buscarPorId(categoriaId);
        itens.put(id, new ItemDTO(id, atual.jogo(), atual.plataforma(), atual.status(),
                atual.tempoJogadoMin(), categoria, atual.nota(), atual.review()));
    }

    @Override
    public synchronized void escreverReview(int id, ReviewDTO dados) {
        ItemDTO atual = buscarPorId(id);
        if (!atual.status().permiteReview()) {
            throw new ErroServidorException(
                    "Só é possível escrever review de item concluído ou platinado!");
        }
        if (dados.nota() == null || dados.nota() < NOTA_MINIMA || dados.nota() > NOTA_MAXIMA) {
            throw new ErroServidorException("A nota deve ser de 1 a 5 estrelas!");
        }
        if (dados.review() == null || dados.review().isBlank()) {
            throw new ErroServidorException("Escreva a sua review!");
        }
        itens.put(id, new ItemDTO(id, atual.jogo(), atual.plataforma(), atual.status(),
                atual.tempoJogadoMin(), atual.categoria(), dados.nota(), dados.review().trim()));
    }

    @Override
    public synchronized void excluir(int id) {
        buscarPorId(id);
        itens.remove(id);
    }

    /**
     * Verifica se algum item usa o jogo, como o servidor faz antes de excluí-lo do catálogo.
     *
     * @param jogoId identificador do jogo
     * @return verdadeiro se o jogo estiver na biblioteca
     * @see RF006.1
     */
    public synchronized boolean usaJogo(int jogoId) {
        return itens.values().stream().anyMatch(item -> item.jogo().id() == jogoId);
    }

    /**
     * Conta os itens com a categoria, para a lista de categorias.
     *
     * @param categoriaId identificador da categoria
     * @return quantidade de itens
     * @see RF011
     */
    public synchronized int contarNaCategoria(int categoriaId) {
        return (int) itens.values().stream()
                .filter(item -> Integer.valueOf(categoriaId).equals(idDaCategoria(item)))
                .count();
    }

    private static Integer idDaCategoria(ItemDTO item) {
        return item.categoria() == null ? null : item.categoria().id();
    }
}
