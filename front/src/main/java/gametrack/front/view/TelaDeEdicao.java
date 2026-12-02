package gametrack.front.view;

/**
 * Tela que grava dados e depois devolve o usuário à tela de onde ele veio.
 *
 * @see RF003
 * @see RF005
 * @see RF007
 * @see RF009
 */
interface TelaDeEdicao {

    /**
     * Define o que fazer depois que os dados forem gravados.
     *
     * @param acao ação a executar, como voltar à lista
     */
    void definirAoSalvar(Runnable acao);

    /**
     * Define o que fazer quando o usuário desiste.
     *
     * @param acao ação a executar, como voltar à lista
     */
    void definirAoCancelar(Runnable acao);

    /**
     * Define o que fazer quando o servidor não reconhece mais a sessão (RNF007).
     *
     * @param acao ação a executar, como voltar ao login
     */
    void definirAoExpirarSessao(Runnable acao);
}
