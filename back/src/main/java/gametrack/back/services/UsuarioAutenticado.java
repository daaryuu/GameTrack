package gametrack.back.services;

import gametrack.back.seguranca.AutenticacaoException;

/**
 * Confere o usuário que as rotas obtiveram da sessão, antes de qualquer regra de negócio.
 *
 * @see RF002
 */
final class UsuarioAutenticado {

    private UsuarioAutenticado() {
    }

    /**
     * Exige um usuário autenticado.
     *
     * @param usuarioId identificador do usuário da sessão
     * @return o mesmo identificador
     * @throws AutenticacaoException se não houver usuário autenticado
     */
    static int exigir(Integer usuarioId) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new AutenticacaoException();
        }
        return usuarioId;
    }
}
