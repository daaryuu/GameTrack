package gametrack.front.cliente;

/**
 * Exceção lançada quando o servidor recusa a requisição por conflito com os dados gravados,
 * como ao excluir do catálogo um jogo que está na biblioteca de algum usuário.
 *
 * @see RF006.1
 */
public class ConflitoException extends ErroServidorException {

    /**
     * Constrói a exceção com a mensagem enviada pelo servidor.
     *
     * @param mensagem mensagem de erro para exibição ao usuário
     */
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
