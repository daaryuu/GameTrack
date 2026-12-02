package gametrack.back.repositories;

import gametrack.back.model.FiltroBiblioteca;
import gametrack.back.model.ItemBiblioteca;
import gametrack.back.model.Plataforma;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repositório de itens para testes, que guarda os itens em memória e aplica os mesmos filtros
 * do banco. Guarda também o último filtro recebido, para conferência.
 */
public class ItemRepositoryFalso implements ItemRepository {

    private final Map<Integer, ItemBiblioteca> itens = new LinkedHashMap<>();
    private FiltroBiblioteca ultimoFiltro;
    private int proximoId = 1;

    /**
     * Devolve os itens guardados.
     *
     * @return itens na ordem de inserção
     */
    public List<ItemBiblioteca> itens() {
        return new ArrayList<>(itens.values());
    }

    /**
     * Devolve o último filtro recebido pela listagem.
     *
     * @return filtro, ou nulo se não houve listagem
     */
    public FiltroBiblioteca ultimoFiltro() {
        return ultimoFiltro;
    }

    @Override
    public List<ItemBiblioteca> listarPorUsuario(int usuarioId, FiltroBiblioteca filtro) {
        ultimoFiltro = filtro;
        return itens.values().stream()
                .filter(item -> item.getUsuarioId() == usuarioId)
                .filter(item -> filtro.plataforma() == null
                        || item.getPlataforma() == filtro.plataforma())
                .filter(item -> filtro.status() == null || item.getStatus() == filtro.status())
                .filter(item -> filtro.categoriaId() == null || (item.getCategoria() != null
                        && filtro.categoriaId().equals(item.getCategoria().id())))
                .toList();
    }

    @Override
    public Optional<ItemBiblioteca> buscarPorId(int id) {
        return Optional.ofNullable(itens.get(id));
    }

    @Override
    public boolean existe(int usuarioId, int jogoId, Plataforma plataforma) {
        return itens.values().stream().anyMatch(item -> item.getUsuarioId() == usuarioId
                && item.getJogo().getId() == jogoId && item.getPlataforma() == plataforma);
    }

    @Override
    public boolean existePorJogo(int jogoId) {
        return itens.values().stream().anyMatch(item -> item.getJogo().getId() == jogoId);
    }

    @Override
    public void inserir(ItemBiblioteca item) {
        ItemBiblioteca gravado = new ItemBiblioteca(proximoId++, item.getUsuarioId(),
                item.getJogo());
        gravado.setPlataforma(item.getPlataforma());
        gravado.setStatus(item.getStatus());
        gravado.setTempoJogadoMin(item.getTempoJogadoMin());
        itens.put(gravado.getId(), gravado);
    }

    @Override
    public boolean atualizar(ItemBiblioteca item) {
        return itens.replace(item.getId(), item) != null;
    }

    @Override
    public boolean excluir(int id) {
        return itens.remove(id) != null;
    }
}
