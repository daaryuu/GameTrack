package gametrack.back.routes;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gametrack.back.config.Mensagens;
import gametrack.back.controllers.CategoriaController;
import gametrack.back.model.NovaCategoriaDTO;
import gametrack.back.model.ResumoCategoriaDTO;
import gametrack.back.seguranca.VerificadorAutenticacao;
import java.io.IOException;
import java.util.List;

/**
 * Registra e trata as rotas HTTP das categorias do usuário autenticado. Em
 * {@code /categorias}, o GET responde 200 com a lista, filtrada pelo trecho {@code nome}, e o
 * POST responde 201 quando a categoria é criada. Os erros são 400 para dados inválidos, 401
 * sem autenticação, 404 para outros caminhos, 405 para outros métodos e 500 para falhas no
 * banco ou inesperadas, sempre como {@code {"mensagem": "..."}}.
 *
 * @see RF011
 * @see RNF003
 */
public class CategoriaRoutes {

    private static final String CAMINHO_CATEGORIAS = "/categorias";
    private static final String METODO_GET = "GET";
    private static final String METODO_POST = "POST";

    private final CategoriaController categoriaController;
    private final VerificadorAutenticacao verificadorAutenticacao;

    /**
     * Constrói o gerenciador de rotas das categorias.
     *
     * @param categoriaController controlador das categorias
     * @param verificadorAutenticacao validador de usuário autenticado
     */
    public CategoriaRoutes(CategoriaController categoriaController,
            VerificadorAutenticacao verificadorAutenticacao) {
        this.categoriaController = categoriaController;
        this.verificadorAutenticacao = verificadorAutenticacao;
    }

    /**
     * Vincula o endpoint {@code /categorias} ao servidor HTTP.
     *
     * @param servidor instância do servidor HTTP
     */
    public void registrar(HttpServer servidor) {
        servidor.createContext(CAMINHO_CATEGORIAS, this::tratarCategorias);
    }

    private void tratarCategorias(HttpExchange troca) throws IOException {
        try {
            atender(troca);
        } catch (IllegalArgumentException e) {
            // Parâmetro da busca mal codificado, como %zz.
            RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_REQUISICAO_INVALIDA,
                    Mensagens.PARAMETROS_INVALIDOS);
        } catch (RuntimeException e) {
            RespostaHttp.enviarFalha(troca, e);
        }
    }

    private void atender(HttpExchange troca) throws IOException {
        // O contexto também recebe caminhos como /categorias/5, que não existem.
        if (!CAMINHO_CATEGORIAS.equals(troca.getRequestURI().getPath())) {
            RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_NAO_ENCONTRADO,
                    Mensagens.CATEGORIA_NAO_ENCONTRADA);
            return;
        }
        switch (troca.getRequestMethod()) {
            case METODO_GET -> listarCategorias(troca);
            case METODO_POST -> criarCategoria(troca);
            default -> RespostaHttp.enviarMensagem(troca,
                    RespostaHttp.STATUS_METODO_NAO_PERMITIDO, Mensagens.METODO_NAO_PERMITIDO);
        }
    }

    private void listarCategorias(HttpExchange troca) throws IOException {
        String nome = ParametrosHttp.consulta(troca.getRequestURI()).get("nome");
        List<ResumoCategoriaDTO> categorias =
                categoriaController.listarCategorias(exigirUsuario(troca), nome);
        RespostaHttp.enviarJson(troca, RespostaHttp.STATUS_OK, categorias);
    }

    private void criarCategoria(HttpExchange troca) throws IOException {
        // A autenticação vem antes da leitura, para não ler dados de quem não entrou.
        Integer usuarioId = exigirUsuario(troca);
        String mensagem = categoriaController.criarCategoria(
                usuarioId, RequisicaoJson.ler(troca, NovaCategoriaDTO.class));
        RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_CRIADO, mensagem);
    }

    private Integer exigirUsuario(HttpExchange troca) {
        return verificadorAutenticacao.exigirUsuarioAutenticado(
                ParametrosHttp.credencial(troca));
    }
}
