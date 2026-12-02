package gametrack.front.cliente;

/**
 * Reúne os clientes usados pelas telas, todos no servidor ou todos em memória.
 *
 * @param usuarios operações de conta
 * @param sessoes autenticação
 * @param jogos catálogo de jogos
 * @param itens biblioteca do usuário autenticado
 * @param categorias categorias do usuário autenticado
 */
public record Clientes(UsuarioCliente usuarios, SessaoCliente sessoes, JogoCliente jogos,
        ItemCliente itens, CategoriaCliente categorias) {
}
