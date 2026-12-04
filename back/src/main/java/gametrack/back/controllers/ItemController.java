package gametrack.back.controllers;

import gametrack.back.config.Mensagens;
import gametrack.back.model.AlteracaoItemDTO;
import gametrack.back.model.AplicacaoCategoriaDTO;
import gametrack.back.model.FiltroItemDTO;
import gametrack.back.model.ItemDTO;
import gametrack.back.model.NovoItemDTO;
import gametrack.back.model.ReviewDTO;
import gametrack.back.services.ItemService;
import java.util.List;

/**
 * Recebe solicitações relacionadas à biblioteca do usuário e delega ao serviço.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011.1
 * @see RF012
 */
public class ItemController {

    private final ItemService itemService;

    /**
     * Constrói o controlador injetando o serviço da biblioteca.
     *
     * @param itemService serviço com as regras de negócio da biblioteca
     */
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * Consulta os itens da biblioteca do usuário.
     *
     * @param usuarioId identificador do usuário autenticado
     * @param filtro filtros enviados pelo cliente
     * @return itens encontrados
     */
    public List<ItemDTO> listarItens(Integer usuarioId, FiltroItemDTO filtro) {
        return itemService.listar(usuarioId, filtro);
    }

    /**
     * Consulta um item da biblioteca do usuário.
     *
     * @param usuarioId identificador do usuário autenticado
     * @param itemId identificador do item
     * @return item encontrado
     */
    public ItemDTO buscarItem(Integer usuarioId, int itemId) {
        return itemService.buscarPorId(usuarioId, itemId);
    }

    /**
     * Processa a solicitação de cadastro de um item.
     *
     * @param usuarioId identificador do usuário autenticado
     * @param dados jogo e plataforma enviados pelo cliente
     * @return mensagem de sucesso
     */
    public String cadastrarItem(Integer usuarioId, NovoItemDTO dados) {
        itemService.cadastrar(usuarioId, dados);
        return Mensagens.ITEM_CADASTRADO_SUCESSO;
    }

    /**
     * Processa a solicitação de alteração de um item.
     *
     * @param usuarioId identificador do usuário autenticado
     * @param itemId identificador do item
     * @param dados novo status e minutos jogados enviados pelo cliente
     * @return mensagem de sucesso
     */
    public String alterarItem(Integer usuarioId, int itemId, AlteracaoItemDTO dados) {
        itemService.alterar(usuarioId, itemId, dados);
        return Mensagens.ITEM_ALTERADO_SUCESSO;
    }

    /**
     * Processa a solicitação de aplicar ou tirar a categoria de um item.
     *
     * @param usuarioId identificador do usuário autenticado
     * @param itemId identificador do item
     * @param dados categoria escolhida pelo cliente; nula tira a categoria
     * @return mensagem de sucesso, que diz se a categoria foi aplicada ou removida
     */
    public String aplicarCategoria(Integer usuarioId, int itemId, AplicacaoCategoriaDTO dados) {
        itemService.aplicarCategoria(usuarioId, itemId, dados);
        return dados.categoriaId() == null
                ? Mensagens.CATEGORIA_REMOVIDA_SUCESSO
                : Mensagens.CATEGORIA_APLICADA_SUCESSO;
    }

    /**
     * Processa a solicitação de escrever a review de um item.
     *
     * @param usuarioId identificador do usuário autenticado
     * @param itemId identificador do item
     * @param dados nota e review enviadas pelo cliente
     * @return mensagem de sucesso
     */
    public String escreverReview(Integer usuarioId, int itemId, ReviewDTO dados) {
        itemService.escreverReview(usuarioId, itemId, dados);
        return Mensagens.REVIEW_SALVA_SUCESSO;
    }

    /**
     * Processa a solicitação de exclusão de um item.
     *
     * @param usuarioId identificador do usuário autenticado
     * @param itemId identificador do item
     * @return mensagem de sucesso
     */
    public String excluirItem(Integer usuarioId, int itemId) {
        itemService.excluir(usuarioId, itemId);
        return Mensagens.ITEM_EXCLUIDO_SUCESSO;
    }
}
