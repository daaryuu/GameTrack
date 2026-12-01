package gametrack.front.cliente;

/**
 * Exceção lançada quando o servidor recusa uma requisição, falha ou não pode ser alcançado.
 * A mensagem já está pronta para ser exibida ao usuário.
 *
 * @see RNF003
 */
public class ErroServidorException extends RuntimeException {

    /**
     * Constrói a exceção com a mensagem para o usuário.
     *
     * @param mensagem mensagem de erro para exibição ao usuário
     */
    public ErroServidorException(String mensagem) {
        super(mensagem);
    }

    /**
     * Constrói a exceção preservando a causa original, como uma falha de conexão.
     *
     * @param mensagem mensagem de erro para exibição ao usuário
     * @param causa exceção original
     */
    public ErroServidorException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
