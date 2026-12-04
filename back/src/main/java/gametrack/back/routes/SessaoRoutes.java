package gametrack.back.routes;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gametrack.back.config.Mensagens;
import gametrack.back.controllers.SessaoController;
import gametrack.back.model.CredenciaisDTO;
import gametrack.back.model.SessaoDTO;
import java.io.IOException;

/**
 * Registra e trata as rotas HTTP de login e de saída. O POST responde 201 com
 * {@code {"token": "..."}}, 400 para JSON inválido e 401 para credenciais incorretas. O DELETE
 * encerra a sessão do cabeçalho {@code Authorization} e responde 200, mesmo que ela já tenha
 * expirado. Outros métodos recebem 405, e falhas no banco ou inesperadas, 500. Os erros vêm
 * como {@code {"mensagem": "..."}}.
 *
 * @see RF002
 * @see RNF003
 */
public class SessaoRoutes {

    private static final String CAMINHO_SESSOES = "/sessoes";
    private static final String METODO_POST = "POST";
    private static final String METODO_DELETE = "DELETE";

    private final SessaoController sessaoController;

    /**
     * Constrói o gerenciador das rotas de login e de saída.
     *
     * @param sessaoController controlador de sessão
     */
    public SessaoRoutes(SessaoController sessaoController) {
        this.sessaoController = sessaoController;
    }

    /**
     * Vincula o endpoint {@code /sessoes} ao servidor HTTP.
     *
     * @param servidor instância do servidor HTTP
     */
    public void registrar(HttpServer servidor) {
        servidor.createContext(CAMINHO_SESSOES, this::tratarRequisicao);
    }

    private void tratarRequisicao(HttpExchange troca) throws IOException {
        try {
            switch (troca.getRequestMethod()) {
                case METODO_POST -> autenticar(troca);
                case METODO_DELETE -> encerrar(troca);
                default -> RespostaHttp.enviarMensagem(troca,
                        RespostaHttp.STATUS_METODO_NAO_PERMITIDO, Mensagens.METODO_NAO_PERMITIDO);
            }
        } catch (RuntimeException e) {
            RespostaHttp.enviarFalha(troca, e);
        }
    }

    private void autenticar(HttpExchange troca) throws IOException {
        SessaoDTO sessao = sessaoController.autenticar(
                RequisicaoJson.ler(troca, CredenciaisDTO.class));
        RespostaHttp.enviarJson(troca, RespostaHttp.STATUS_CRIADO, sessao);
    }

    private void encerrar(HttpExchange troca) throws IOException {
        String mensagem = sessaoController.encerrar(ParametrosHttp.credencial(troca));
        RespostaHttp.enviarMensagem(troca, RespostaHttp.STATUS_OK, mensagem);
    }
}
