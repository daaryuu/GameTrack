package gametrack.back.repositories;

import gametrack.back.model.Categoria;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Repositório de categorias para testes, que guarda as categorias em memória e compara os
 * nomes sem diferenciar maiúsculas, como o banco.
 */
public class CategoriaRepositoryFalso implements CategoriaRepository {

    private final Map<Integer, Categoria> categorias = new LinkedHashMap<>();
    private int proximoId = 1;

    /**
     * Devolve as categorias guardadas.
     *
     * @return categorias na ordem de inserção
     */
    public List<Categoria> categorias() {
        return new ArrayList<>(categorias.values());
    }

    @Override
    public List<Categoria> listarPorUsuario(int usuarioId) {
        return categorias.values().stream()
                .filter(categoria -> categoria.usuarioId() == usuarioId)
                .sorted(Comparator.comparing(categoria -> categoria.nome().toLowerCase(
                        Locale.ROOT)))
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
        categorias.put(id, new Categoria(id, categoria.usuarioId(), categoria.nome()));
    }
}
