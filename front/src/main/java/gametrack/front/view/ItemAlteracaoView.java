package gametrack.front.view;

import gametrack.front.cliente.CategoriaCliente;
import gametrack.front.cliente.ItemCliente;
import gametrack.front.componentes.CaixaOpcoes;
import gametrack.front.componentes.CampoTextoComDica;
import gametrack.front.componentes.PainelArredondado;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import gametrack.front.dto.AlteracaoItemDTO;
import gametrack.front.dto.ItemDTO;
import gametrack.front.dto.ResumoCategoriaDTO;
import gametrack.front.dto.Status;
import java.awt.BorderLayout;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Tela de alteração de item da biblioteca. O usuário troca o status, informa as horas
 * jogadas na sessão, que são somadas ao total (RF009.2), e escolhe a categoria do item
 * (RF011.1). Ao abrir, busca os dados atuais do item, como no diagrama de sequência do RF009.
 *
 * @see RF009
 * @see RF011.1
 */
public class ItemAlteracaoView extends FormularioItem {

    private static final Textos TEXTOS = new Textos("Alterar jogo",
            "Atualize o status, o tempo jogado e a categoria.", "Salvar alterações",
            "Não foi possível salvar as alterações");
    private static final String TEMPO_INVALIDO =
            "Informe o tempo da sessão em horas, de 0 a 24, como 1,5.";
    private static final String ITEM_ALTERADO = "Item alterado com sucesso!";
    private static final String ALTERACOES_SALVAS = "As alterações foram salvas.";
    private static final String SEM_CATEGORIA = "Sem categoria";
    private static final int MARGEM = 14;

    private final ItemCliente itens;
    private final int itemId;
    private final Rotulo resumo = new Rotulo("Carregando…", Tema.TEXTO);
    private final Rotulo totalJogado = new Rotulo(" ", Tema.TEXTO_SECUNDARIO);
    private final CaixaOpcoes campoStatus = new CaixaOpcoes();
    private final CampoTextoComDica campoHoras = new CampoTextoComDica("0");
    private final CaixaOpcoes campoCategoria = new CaixaOpcoes();
    private List<ResumoCategoriaDTO> categoriasDoUsuario = List.of();
    private Integer categoriaAtual;

    /**
     * Monta a tela e carrega os dados atuais do item e as categorias do usuário.
     *
     * @param itens acesso à biblioteca
     * @param categorias acesso às categorias, para escolher a do item
     * @param itemId identificador do item
     */
    public ItemAlteracaoView(ItemCliente itens, CategoriaCliente categorias, int itemId) {
        super(TEXTOS);
        this.itens = itens;
        this.itemId = itemId;
        adicionar(criarResumo());
        adicionarCampo("Status", campoStatus);
        adicionarCampo("Tempo jogado nesta sessão (opcional)", criarCampoHoras());
        adicionar(totalJogado);
        adicionarCampo("Categoria (opcional)", campoCategoria);
        adicionarBotoes(this::salvar);
        aguardarDados();
        executar(() -> new Dados(itens.buscarPorId(itemId), categorias.listar(null)),
                this::preencher);
    }

    private PainelArredondado criarResumo() {
        PainelArredondado caixa = new PainelArredondado(Tema.FUNDO_CARTAO, Tema.FUNDO_CARTAO);
        caixa.setBorder(BorderFactory.createEmptyBorder(MARGEM, MARGEM, MARGEM, MARGEM));
        caixa.add(resumo, BorderLayout.CENTER);
        return caixa;
    }

    private JPanel criarCampoHoras() {
        JPanel painel = new JPanel(new BorderLayout(MARGEM, 0));
        painel.setOpaque(false);
        painel.add(campoHoras, BorderLayout.CENTER);
        painel.add(new Rotulo("horas", Tema.TEXTO_SECUNDARIO), BorderLayout.EAST);
        return painel;
    }

    private void preencher(Dados dados) {
        ItemDTO item = dados.item();
        resumo.setText(item.jogo().titulo() + " · " + item.plataforma().rotulo());
        campoStatus.removeAllItems();
        Arrays.stream(Status.values()).map(Status::rotulo).forEach(campoStatus::addItem);
        campoStatus.setSelectedIndex(item.status().ordinal());
        totalJogado.setText("Total jogado até agora: "
                + TempoJogado.formatar(item.tempoJogadoMin()));
        preencherCategorias(dados.categorias(), item);
        liberarConfirmacao();
    }

    private void preencherCategorias(List<ResumoCategoriaDTO> categorias, ItemDTO item) {
        categoriasDoUsuario = categorias;
        categoriaAtual = item.categoria() == null ? null : item.categoria().id();
        campoCategoria.definirOpcoes(SEM_CATEGORIA,
                categorias.stream().map(ResumoCategoriaDTO::nome).toList());
        // A primeira opção é "Sem categoria"; as demais seguem a ordem da lista.
        int posicao = categorias.stream().map(ResumoCategoriaDTO::id).toList()
                .indexOf(categoriaAtual);
        campoCategoria.setSelectedIndex(posicao + 1);
    }

    private void salvar() {
        OptionalInt minutos = TempoJogado.minutosDeHoras(campoHoras.getText());
        if (minutos.isEmpty()) {
            informarErro(TEMPO_INVALIDO);
            return;
        }
        Status status = Status.values()[campoStatus.getSelectedIndex()];
        AlteracaoItemDTO dados = new AlteracaoItemDTO(status, minutos.getAsInt());
        Integer categoria = categoriaEscolhida();
        executar(() -> {
            itens.alterar(itemId, dados);
            if (!Objects.equals(categoria, categoriaAtual)) {
                itens.aplicarCategoria(itemId, categoria);
            }
            return dados;
        }, alterado -> concluir(ITEM_ALTERADO, ALTERACOES_SALVAS));
    }

    private Integer categoriaEscolhida() {
        int posicao = campoCategoria.getSelectedIndex();
        return posicao <= 0 ? null : categoriasDoUsuario.get(posicao - 1).id();
    }

    /**
     * Dados buscados ao abrir a tela.
     *
     * @param item dados atuais do item
     * @param categorias categorias do usuário, para a caixa de categoria
     */
    private record Dados(ItemDTO item, List<ResumoCategoriaDTO> categorias) {
    }
}
