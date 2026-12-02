package gametrack.back.services;

import gametrack.back.config.Mensagens;

/**
 * Exceção lançada ao tentar excluir do catálogo um jogo que está na biblioteca de algum
 * usuário.
 *
 * @see RF006.1
 */
public class JogoEmUsoException extends RuntimeException {

    /**
     * Constrói a exceção com a mensagem do RF006.1.
     */
    public JogoEmUsoException() {
        super(Mensagens.JOGO_EM_USO);
    }
}
