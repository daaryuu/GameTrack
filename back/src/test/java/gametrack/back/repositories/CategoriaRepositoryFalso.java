package gametrack.back.repositories;

import gametrack.back.model.Categoria;
import gametrack.back.model.ResumoCategoria;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Repositório de categorias para testes, que guarda as categorias em memória e compara os
 * nomes sem diferenciar maiúsculas, como o banco. A quantidade de jogos de cada categoria é
 * definida pelo teste.
 */
public class CategoriaRepositoryFalso implements CategoriaRepository {

    private final Map<Integer, Categoria> categorias = new LinkedHashMap<>();
    private final Map<Integer, Integer> jogos = new HashMap<>();
    private int proximoId = 1;

    /**
     * Devolve as categorias guardadas.
     *
     * @return categorias na ordem de inserção
     */
    public List<Categoria> categorias() {
        return new ArrayList<>(categorias.values());
    }

    /**
     * Define quantos itens usam a categoria, para a listagem.
     *
     * @param categoriaId identificador da categoria
     * @param quantidade quantidade de itens
     */
    public void definirJogos(int categoriaId, int quantidade) {
        jogos.put(categoriaId, quantidade);
    }

    @Override
    public List<ResumoCategoria> listarPorUsuario(int usuarioId, String nome) {
        String trecho = nome == null ? "" : nome.trim().toLowerCase(Locale.ROOT);
        return categorias.values().stream()
                .filter(categoria -> categoria.usuarioId() == usuarioId)
                .filter(categoria -> minusculas(categoria).contains(trecho))
                .sorted(Comparator.comparing(CategoriaRepositoryFalso::minusculas))
                .map(categoria -> new ResumoCategoria(
                        categoria, jogos.getOrDefault(categoria.id(), 0)))
                .toList();
    }

    @Override
    public Optional<Categoria> buscarPorId(int id) {
        return Optional.ofNullable(categorias.get(id));
    }

    @Override
    public boolean existeNome(int usuarioId, String nome) {
        return categorias.values().stream().anyMatch(categoria ->
                categoria.usuarioId() == usuarioId && categoria.nome().equalsIgnoreCase(nome));
    }

    @Override
    public void inserir(Categoria categoria) {
        int id = proximoId++;
        categorias.put(id, new Categoria(
                id, categoria.usuarioId(), categoria.nome(), categoria.descricao()));
    }

    private static String minusculas(Categoria categoria) {
        return categoria.nome().toLowerCase(Locale.ROOT);
    }
}
