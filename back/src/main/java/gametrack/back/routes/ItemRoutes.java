package gametrack.back.routes;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gametrack.back.config.Mensagens;
import gametrack.back.controllers.ItemController;
import gametrack.back.model.AlteracaoItemDTO;
import gametrack.back.model.AplicacaoCategoriaDTO;
import gametrack.back.model.FiltroItemDTO;
import gametrack.back.model.ItemDTO;
import gametrack.back.model.NovoItemDTO;
import gametrack.back.model.ReviewDTO;
import gametrack.back.seguranca.VerificadorAutenticacao;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Registra e trata as rotas HTTP da biblioteca do usuário autenticado.
 * Em {@code /itens}, o GET responde 200 com a lista, filtrada por {@code plataforma},
 * {@code genero}, {@code status} e {@code categoria}, e o POST responde 201 quando o item é
 * cadastrado. Em {@code /itens/{id}}, o GET responde 200 com o item, e o PUT e o DELETE, 200
 * quando ele é alterado ou excluído. Em {@code /itens/{id}/categoria}, o PUT responde 200
 * quando a categoria é aplicada ou retirada, e em {@code /itens/{id}/review}, quando a review
 * e a nota são gravadas. Os erros são 400 para dados inválidos, 401 sem
 * autenticação, 404 para item, jogo ou categoria inexistente, 405 para outros métodos e 500
 * para falhas no banco ou inesperadas, sempre como {@code {"mensagem": "..."}}.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011.1
 * @see RF012
 * @see RNF003
 */
public class ItemRoutes {

    private static final String CAMINHO_ITENS = "/itens";
    private static final String CAMINHO_ITEM = "/itens/";
    private static final String SUFIXO_CATEGORIA = "/categoria";
    private static final String SUFIXO_REVIEW = "/review";
    private static final String METODO_GET = "GET";
    private static final String METODO_POST = "POST";
    private static final String METODO_PUT = "PUT";
    private static final String METODO_DELETE = "DELETE";

    private final ItemController itemController;
    private final VerificadorAutenticacao verificadorAutenticacao;

    /**
     * Constrói o gerenciador de rotas da biblioteca.
     *
     * @param itemController controlador da biblioteca
     * @param verificadorAutenticacao validador de usuário autenticado
     */
    public ItemRoutes(
            ItemController itemController, VerificadorAutenticacao verificadorAutenticacao) {
        this.itemController = itemController;
        this.verificadorAutenticacao = verificadorAutenticacao;
    }

    /**
     * Vincula os endpoints {@code /itens} e {@code /itens/{id}} ao servidor HTTP.
     *
     * @param servidor instância do servidor HTTP
     */
    public void registrar(HttpServer servidor) {
        servidor.createContext(CAMINHO_ITENS, this::tratarBiblioteca);
        servidor.createContext(CAMINHO_ITEM, this::tratarItem);
    }

    private void tratarBiblioteca(HttpExchange troca) throws IOException {
        try {
            switch (troca.getRequestMethod()) {
                case METODO_GET -> listarItens(troca);
                case METODO_POST -> cadastrarItem(troca);
                default -> recusarMetodo(troca);
            }
        } catch (IllegalArgumentException e) {
            RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_REQUISICAO_INVALIDA,
                    Mensagens.PARAMETROS_INVALIDOS);
        } catch (RuntimeException e) {
            RespostaHttp.enviarFalha(troca, e);
        }
    }

    private void tratarItem(HttpExchange troca) throws IOException {
        String caminho = troca.getRequestURI().getPath();
        try {
            if (caminho.endsWith(SUFIXO_CATEGORIA)) {
                atenderSoPut(troca, this::aplicarCategoria);
            } else if (caminho.endsWith(SUFIXO_REVIEW)) {
                atenderSoPut(troca, this::escreverReview);
            } else {
                atenderItem(troca);
            }
        } catch (RuntimeException e) {
            RespostaHttp.enviarFalha(troca, e);
        }
    }

    private void atenderItem(HttpExchange troca) throws IOException {
        switch (troca.getRequestMethod()) {
            case METODO_GET -> buscarItem(troca);
            case METODO_PUT -> alterarItem(troca);
            case METODO_DELETE -> excluirItem(troca);
            default -> recusarMetodo(troca);
        }
    }

    /** Os caminhos {@code /itens/{id}/categoria} e {@code /itens/{id}/review} só aceitam PUT. */
    private void atenderSoPut(HttpExchange troca, Operacao operacao) throws IOException {
        if (METODO_PUT.equals(troca.getRequestMethod())) {
            operacao.executar(troca);
        } else {
            recusarMetodo(troca);
        }
    }

    private void recusarMetodo(HttpExchange troca) throws IOException {
        RespostaHttp.enviarMensagem(troca,
                RespostaHttp.STATUS_METODO_NAO_PERMITIDO, Mensagens.METODO_NAO_PERMITIDO);
    }

    private void listarItens(HttpExchange troca) throws IOException {
        Map<String, String> parametros = ParametrosHttp.consulta(troca.getRequestURI());
        FiltroItemDTO filtro = new FiltroItemDTO(parametros.get("plataforma"),
                parametros.get("genero"), parametros.get("status"), parametros.get("categoria"));
        List<ItemDTO> itens = itemController.listarItens(exigirUsuario(troca), filtro);
        RespostaHttp.enviarJson(troca, RespostaHttp.STATUS_OK, itens);
    }

    private void cadastrarItem(HttpExchange troca) throws IOException {
        // A autenticação vem antes da leitura, para não ler dados de quem não entrou.
        Integer usuarioId = exigirUsuario(troca);
        String mensagem = itemController.cadastrarItem(
                usuarioId, RequisicaoJson.ler(troca, NovoItemDTO.class));
        RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_CRIADO, mensagem);
    }

    private void buscarItem(HttpExchange troca) throws IOException {
        ItemDTO item = itemController.buscarItem(exigirUsuario(troca), extrairId(troca));
        RespostaHttp.enviarJson(troca, RespostaHttp.STATUS_OK, item);
    }

    private void alterarItem(HttpExchange troca) throws IOException {
        Integer usuarioId = exigirUsuario(troca);
        String mensagem = itemController.alterarItem(
                usuarioId, extrairId(troca), RequisicaoJson.ler(troca, AlteracaoItemDTO.class));
        RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_OK, mensagem);
    }

    private void excluirItem(HttpExchange troca) throws IOException {
        String mensagem = itemController.excluirItem(exigirUsuario(troca), extrairId(troca));
        RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_OK, mensagem);
    }

    private void aplicarCategoria(HttpExchange troca) throws IOException {
        Integer usuarioId = exigirUsuario(troca);
        String mensagem = itemController.aplicarCategoria(usuarioId,
                extrairIdAntesDe(troca, SUFIXO_CATEGORIA),
                RequisicaoJson.ler(troca, AplicacaoCategoriaDTO.class));
        RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_OK, mensagem);
    }

    private void escreverReview(HttpExchange troca) throws IOException {
        Integer usuarioId = exigirUsuario(troca);
        String mensagem = itemController.escreverReview(usuarioId,
                extrairIdAntesDe(troca, SUFIXO_REVIEW), RequisicaoJson.ler(troca, ReviewDTO.class));
        RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_OK, mensagem);
    }

    private int extrairId(HttpExchange troca) {
        return ParametrosHttp.idNoCaminho(troca, CAMINHO_ITEM, Mensagens.ITEM_NAO_ENCONTRADO);
    }

    /** Lê o {@code 5} de {@code /itens/5/categoria} ou de {@code /itens/5/review}. */
    private int extrairIdAntesDe(HttpExchange troca, String sufixo) {
        String caminho = troca.getRequestURI().getPath();
        int fim = caminho.length() - sufixo.length();
        // Em /itens/categoria não sobra trecho para o identificador.
        String trecho = fim > CAMINHO_ITEM.length()
                ? caminho.substring(CAMINHO_ITEM.length(), fim)
                : "";
        return ParametrosHttp.idNoTrecho(trecho, Mensagens.ITEM_NAO_ENCONTRADO);
    }

    private Integer exigirUsuario(HttpExchange troca) {
        return verificadorAutenticacao.exigirUsuarioAutenticado(
                ParametrosHttp.credencial(troca));
    }

    /** Operação sobre um item, chamada depois de conferido o método HTTP. */
    @FunctionalInterface
    private interface Operacao {

        void executar(HttpExchange troca) throws IOException;
    }
}
