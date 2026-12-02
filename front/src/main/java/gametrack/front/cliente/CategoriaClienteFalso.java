package gametrack.front.cliente;

import gametrack.front.dto.CategoriaDTO;
import gametrack.front.dto.NovaCategoriaDTO;
import gametrack.front.dto.ResumoCategoriaDTO;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.IntUnaryOperator;

/**
 * Implementação de {@link CategoriaCliente} que guarda as categorias em memória e imita as
 * respostas do servidor. Serve para desenvolver e testar as telas sem o servidor.
 *
 * @see RF011
 */
public class CategoriaClienteFalso implements CategoriaCliente {

    private static final int TAMANHO_MAXIMO_NOME = 40;
    private static final int TAMANHO_MAXIMO_DESCRICAO = 200;

    private final List<CategoriaDTO> categorias = new ArrayList<>();
    private int proximoId = 1;
    private IntUnaryOperator contarJogos = categoriaId -> 0;

    @Override
    public synchronized List<ResumoCategoriaDTO> listar(String nome) {
        String trecho = nome == null ? "" : minusculas(nome.trim());
        return categorias.stream()
                .filter(categoria -> minusculas(categoria.nome()).contains(trecho))
                .sorted(Comparator.comparing(categoria -> minusculas(categoria.nome())))
                .map(categoria -> new ResumoCategoriaDTO(categoria.id(), categoria.nome(),
                        categoria.descricao(), contarJogos.applyAsInt(categoria.id())))
                .toList();
    }

    @Override
    public synchronized void criar(NovaCategoriaDTO dados) {
        String nome = dados.nome() == null ? "" : dados.nome().trim();
        String descricao = dados.descricao() == null || dados.descricao().isBlank()
                ? null : dados.descricao().trim();
        validar(nome, descricao);
        categorias.add(new CategoriaDTO(proximoId++, nome, descricao));
    }

    /**
     * Busca uma categoria, como o servidor faz ao aplicá-la a um item.
     *
     * @param id identificador da categoria
     * @return categoria encontrada
     * @throws ErroServidorException se a categoria não existir
     */
    public synchronized CategoriaDTO buscarPorId(int id) {
        return categorias.stream().filter(categoria -> categoria.id() == id).findFirst()
                .orElseThrow(() -> new ErroServidorException("Categoria não encontrada!"));
    }

    /**
     * Define como contar os jogos de cada categoria, que ficam na biblioteca.
     *
     * @param contagem recebe o identificador da categoria e devolve a quantidade de itens
     */
    public void definirContagem(IntUnaryOperator contagem) {
        this.contarJogos = contagem;
    }

    private void validar(String nome, String descricao) {
        if (nome.isEmpty()) {
            throw new ErroServidorException("Informe o nome da categoria!");
        }
        if (nome.length() > TAMANHO_MAXIMO_NOME) {
            throw new ErroServidorException(
                    "O nome da categoria deve ter no máximo 40 caracteres!");
        }
        if (descricao != null && descricao.length() > TAMANHO_MAXIMO_DESCRICAO) {
            throw new ErroServidorException(
                    "A descrição da categoria deve ter no máximo 200 caracteres!");
        }
        if (categorias.stream().anyMatch(categoria -> categoria.nome().equalsIgnoreCase(nome))) {
            throw new ErroServidorException("Você já tem uma categoria com esse nome!");
        }
    }

    private static String minusculas(String texto) {
        return texto.toLowerCase(Locale.ROOT);
    }
}
