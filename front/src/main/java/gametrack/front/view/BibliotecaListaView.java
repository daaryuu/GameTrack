package gametrack.front.view;

import gametrack.front.cliente.CategoriaCliente;
import gametrack.front.cliente.ErroServidorException;
import gametrack.front.cliente.ItemCliente;
import gametrack.front.cliente.NaoAutenticadoException;
import gametrack.front.componentes.BarraRolagemEscura;
import gametrack.front.componentes.BotaoArredondado;
import gametrack.front.componentes.CaixaOpcoes;
import gametrack.front.componentes.Dialogo;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import gametrack.front.dto.FiltroItemDTO;
import gametrack.front.dto.ItemDTO;
import gametrack.front.dto.Plataforma;
import gametrack.front.dto.ResumoCategoriaDTO;
import gametrack.front.dto.Status;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Tela I_BibliotecaLista: lista os itens da biblioteca do usuário, com filtros de plataforma,
 * gênero, status (RF008) e categoria (RF011), e dá acesso ao cadastro (RF007), à alteração
 * (RF009) e à exclusão (RF010) dos itens. Os filtros valem assim que são escolhidos.
 *
 * @see RF008
 * @see RF011
 */
public class BibliotecaListaView extends JPanel {

    private static final String BIBLIOTECA_VAZIA = "Sua biblioteca está vazia.";
    private static final String NENHUM_ITEM = "Nenhum jogo encontrado.";
    private static final String ERRO_AO_CARREGAR = "Não foi possível carregar a biblioteca";
    private static final String ITEM_EXCLUIDO = "Item excluído com sucesso!";
    private static final String PADRAO_PLATAFORMA = "Todas as plataformas";
    private static final String PADRAO_GENERO = "Todos os gêneros";
    private static final String PADRAO_CATEGORIA = "Todas as categorias";
    private static final String TODOS_OS_STATUS = "Todos";
    private static final int MARGEM = 24;
    private static final int ESPACO = 16;
    private static final int ESPACO_PEQUENO = 8;
    private static final float TAMANHO_TITULO = 26f;
    private static final float TAMANHO_SECAO = 15f;

    private final ItemCliente itens;
    private final CategoriaCliente categorias;
    private final CaixaOpcoes campoPlataforma = new CaixaOpcoes();
    private final CaixaOpcoes campoGenero = new CaixaOpcoes();
    private final CaixaOpcoes campoCategoria = new CaixaOpcoes();
    private List<ResumoCategoriaDTO> categoriasDoUsuario = List.of();
    private final List<BotaoArredondado> botoesStatus = new ArrayList<>();
    private final JPanel lista = new JPanel();
    private final Rotulo contagem = new Rotulo(" ", Tema.TEXTO_SECUNDARIO);
    private final BotaoArredondado botaoCatalogo =
            new BotaoArredondado("Catálogo de Jogos", Tema.FUNDO_BOTAO_SECUNDARIO);
    private final BotaoArredondado botaoCategorias =
            new BotaoArredondado("Minhas Categorias", Tema.FUNDO_BOTAO_SECUNDARIO);
    private final BotaoArredondado botaoSair =
            new BotaoArredondado("Sair", Tema.FUNDO_BOTAO_SECUNDARIO);
    private final BotaoArredondado botaoAdicionar =
            new BotaoArredondado("+  Adicionar novo jogo", Tema.ROXO);
    private Status statusEscolhido;
    private boolean ajustandoFiltros;
    private Consumer<ItemDTO> aoAlterar = item -> { };
    private Consumer<ItemDTO> aoVerDetalhes = item -> { };
    private Runnable aoExpirarSessao = () -> { };

    /**
     * Cria a tela e já carrega a biblioteca inteira.
     *
     * @param itens acesso à biblioteca, no servidor ou em memória
     * @param categorias acesso às categorias, para o filtro de categoria
     */
    public BibliotecaListaView(ItemCliente itens, CategoriaCliente categorias) {
        super(new BorderLayout(0, ESPACO));
        this.itens = itens;
        this.categorias = categorias;
        setBackground(Tema.FUNDO_JANELA);
        setBorder(BorderFactory.createEmptyBorder(MARGEM, MARGEM, MARGEM, MARGEM));
        add(criarTopo(), BorderLayout.NORTH);
        add(criarCorpo(), BorderLayout.CENTER);
        add(botaoAdicionar, BorderLayout.SOUTH);
        recarregar();
    }

    /**
     * Define o que acontece ao clicar em "Catálogo de Jogos".
     *
     * @param acao ação a executar
     */
    public void definirAoAbrirCatalogo(Runnable acao) {
        botaoCatalogo.addActionListener(evento -> acao.run());
    }

    /**
     * Define o que acontece ao clicar em "Adicionar novo jogo" (RF007).
     *
     * @param acao ação a executar
     */
    public void definirAoAdicionar(Runnable acao) {
        botaoAdicionar.addActionListener(evento -> acao.run());
    }

    /**
     * Define o que acontece ao clicar em "Alterar jogo" (RF009).
     *
     * @param acao recebe o item da linha clicada
     */
    public void definirAoAlterar(Consumer<ItemDTO> acao) {
        this.aoAlterar = acao;
    }

    /**
     * Define o que acontece ao clicar em "Detalhes" (I_ItemDetalhe).
     *
     * @param acao recebe o item da linha clicada
     */
    public void definirAoVerDetalhes(Consumer<ItemDTO> acao) {
        this.aoVerDetalhes = acao;
    }

    /**
     * Define o que acontece quando o servidor não reconhece mais a sessão (RNF007).
     *
     * @param acao ação a executar, como voltar ao login
     */
    public void definirAoExpirarSessao(Runnable acao) {
        this.aoExpirarSessao = acao;
    }

    /**
     * Define o que acontece ao clicar em "Minhas Categorias" (RF011).
     *
     * @param acao ação a executar
     */
    public void definirAoAbrirCategorias(Runnable acao) {
        botaoCategorias.addActionListener(evento -> acao.run());
    }

    /**
     * Define o que acontece ao clicar em "Sair".
     *
     * @param acao ação a executar, como encerrar a sessão e voltar ao login
     */
    public void definirAoSair(Runnable acao) {
        botaoSair.addActionListener(evento -> acao.run());
    }

    /** Busca de novo a biblioteca inteira, sem filtros, para mostrar dados atualizados. */
    public void recarregar() {
        recarregar(null);
    }

    /**
     * Busca de novo a biblioteca e mostra só os jogos de uma categoria, como ao clicar em
     * "Ver jogos" na lista de categorias.
     *
     * @param categoriaId categoria escolhida
     * @see RF011
     */
    public void mostrarCategoria(int categoriaId) {
        recarregar(categoriaId);
    }

    private void recarregar(Integer categoriaId) {
        semDisparar(() -> {
            campoPlataforma.definirOpcoes(PADRAO_PLATAFORMA,
                    Arrays.stream(Plataforma.values()).map(Plataforma::rotulo).toList());
            // Os gêneros e as categorias são refeitos quando os dados chegam.
            campoGenero.definirOpcoes(PADRAO_GENERO, List.of());
            campoCategoria.definirOpcoes(PADRAO_CATEGORIA, List.of());
            escolherStatus(null);
        });
        new Tarefa<>(() -> new DadosIniciais(itens.listar(FiltroItemDTO.semFiltro()),
                categorias.listar(null)), dados -> aplicar(dados, categoriaId),
                this::tratarErro).execute();
    }

    private void aplicar(DadosIniciais dados, Integer categoriaId) {
        categoriasDoUsuario = dados.categorias();
        List<Integer> ids = categoriasDoUsuario.stream().map(ResumoCategoriaDTO::id).toList();
        int posicao = ids.indexOf(categoriaId);
        semDisparar(() -> {
            atualizarGeneros(dados.todos());
            campoCategoria.definirOpcoes(PADRAO_CATEGORIA,
                    categoriasDoUsuario.stream().map(ResumoCategoriaDTO::nome).toList());
            // A primeira opção da caixa é a que não filtra.
            campoCategoria.setSelectedIndex(posicao + 1);
        });
        if (posicao >= 0) {
            carregar(montarFiltro());
        } else {
            exibir(dados.todos(), FiltroItemDTO.semFiltro());
        }
    }

    /** Muda as caixas e os botões de filtro sem consultar a biblioteca a cada mudança. */
    private void semDisparar(Runnable ajuste) {
        // Guarda o valor anterior, porque um ajuste pode estar dentro de outro.
        boolean anterior = ajustandoFiltros;
        ajustandoFiltros = true;
        ajuste.run();
        ajustandoFiltros = anterior;
    }

    private JPanel criarTopo() {
        JPanel topo = painel(new BorderLayout(0, ESPACO));
        topo.add(criarCabecalho(), BorderLayout.NORTH);
        topo.add(criarFiltros(), BorderLayout.CENTER);
        return topo;
    }

    private JPanel criarCabecalho() {
        JPanel textos = painel(null);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(new Rotulo("Minha biblioteca", TAMANHO_TITULO));
        textos.add(Box.createVerticalStrut(ESPACO_PEQUENO));
        textos.add(new Rotulo("Seus jogos, suas próximas conquistas.", Tema.TEXTO_SECUNDARIO));
        JPanel botao = painel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        botao.add(botaoCatalogo);
        botao.add(Box.createHorizontalStrut(ESPACO_PEQUENO));
        botao.add(botaoCategorias);
        botao.add(Box.createHorizontalStrut(ESPACO_PEQUENO));
        botao.add(botaoSair);
        JPanel cabecalho = painel(new BorderLayout());
        cabecalho.add(textos, BorderLayout.WEST);
        cabecalho.add(botao, BorderLayout.EAST);
        return cabecalho;
    }

    private JPanel criarFiltros() {
        campoPlataforma.addActionListener(evento -> aoMudarFiltro());
        campoGenero.addActionListener(evento -> aoMudarFiltro());
        campoCategoria.addActionListener(evento -> aoMudarFiltro());
        JPanel caixas = painel(new GridLayout(2, 2, ESPACO, ESPACO));
        caixas.add(campoRotulado("Plataforma", campoPlataforma));
        caixas.add(campoRotulado("Gênero", campoGenero));
        caixas.add(campoRotulado("Categoria", campoCategoria));
        JPanel filtros = painel(new BorderLayout(0, ESPACO));
        filtros.add(caixas, BorderLayout.NORTH);
        filtros.add(campoRotulado("Status de conclusão", criarBotoesStatus()),
                BorderLayout.CENTER);
        return filtros;
    }

    private JPanel criarBotoesStatus() {
        JPanel botoes = painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botoes.add(botaoStatus(TODOS_OS_STATUS, null));
        for (Status status : Status.values()) {
            botoes.add(Box.createHorizontalStrut(ESPACO_PEQUENO));
            botoes.add(botaoStatus(status.rotulo(), status));
        }
        return botoes;
    }

    private BotaoArredondado botaoStatus(String texto, Status status) {
        BotaoArredondado botao = new BotaoArredondado(texto, Tema.FUNDO_BOTAO_SECUNDARIO);
        botao.putClientProperty(Status.class, status);
        botao.addActionListener(evento -> escolherStatus(status));
        botoesStatus.add(botao);
        return botao;
    }

    private JPanel criarCorpo() {
        JPanel titulo = painel(new BorderLayout());
        titulo.add(new Rotulo("Seus jogos", TAMANHO_SECAO), BorderLayout.WEST);
        titulo.add(contagem, BorderLayout.EAST);
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        JPanel conteudo = painel(new BorderLayout());
        conteudo.add(lista, BorderLayout.NORTH);
        JPanel corpo = painel(new BorderLayout(0, ESPACO_PEQUENO));
        corpo.add(titulo, BorderLayout.NORTH);
        corpo.add(BarraRolagemEscura.criarPainel(conteudo, Tema.FUNDO_JANELA),
                BorderLayout.CENTER);
        return corpo;
    }

    private void escolherStatus(Status status) {
        statusEscolhido = status;
        for (BotaoArredondado botao : botoesStatus) {
            boolean escolhido = botao.getClientProperty(Status.class) == status;
            botao.definirCor(escolhido ? Tema.ROXO : Tema.FUNDO_BOTAO_SECUNDARIO);
        }
        aoMudarFiltro();
    }

    private void aoMudarFiltro() {
        if (!ajustandoFiltros) {
            carregar(montarFiltro());
        }
    }

    private FiltroItemDTO montarFiltro() {
        int plataforma = campoPlataforma.getSelectedIndex();
        int genero = campoGenero.getSelectedIndex();
        int categoria = campoCategoria.getSelectedIndex();
        // A primeira opção de cada caixa é a que não filtra.
        return new FiltroItemDTO(
                plataforma <= 0 ? null : Plataforma.values()[plataforma - 1],
                genero <= 0 ? null : (String) campoGenero.getSelectedItem(),
                statusEscolhido,
                categoria <= 0 ? null : categoriasDoUsuario.get(categoria - 1).id());
    }

    private void carregar(FiltroItemDTO filtro) {
        new Tarefa<>(() -> itens.listar(filtro),
                encontrados -> exibir(encontrados, filtro), this::tratarErro).execute();
    }

    private void exibir(List<ItemDTO> encontrados, FiltroItemDTO filtro) {
        boolean semFiltro = FiltroItemDTO.semFiltro().equals(filtro);
        if (semFiltro) {
            atualizarGeneros(encontrados);
        }
        lista.removeAll();
        if (encontrados.isEmpty()) {
            lista.add(new Rotulo(semFiltro ? BIBLIOTECA_VAZIA : NENHUM_ITEM, Tema.TEXTO));
        }
        LinhaItem.Acoes acoes = new LinhaItem.Acoes(aoVerDetalhes, aoAlterar,
                this::confirmarExclusao);
        encontrados.forEach(item -> lista.add(new LinhaItem(item, acoes)));
        contagem.setText(encontrados.size() == 1 ? "1 jogo" : encontrados.size() + " jogos");
        lista.revalidate();
        lista.repaint();
    }

    private void atualizarGeneros(List<ItemDTO> todos) {
        semDisparar(() -> campoGenero.definirOpcoes(PADRAO_GENERO, todos.stream()
                .map(item -> item.jogo().genero()).distinct().sorted().toList()));
    }

    private void confirmarExclusao(ItemDTO item) {
        boolean confirmado = Dialogo.confirmar(this, new Dialogo.Confirmacao(
                "Excluir jogo da biblioteca?",
                "Deseja excluir “" + item.jogo().titulo() + "” ("
                        + item.plataforma().rotulo() + ") da sua biblioteca?\n"
                        + "O jogo continua no catálogo.",
                "Excluir jogo"));
        if (confirmado) {
            new Tarefa<>(() -> {
                itens.excluir(item.id());
                return item;
            }, excluido -> concluirExclusao(), this::tratarErro).execute();
        }
    }

    private void concluirExclusao() {
        recarregar();
        Dialogo.informar(this, ITEM_EXCLUIDO);
    }

    private void tratarErro(Throwable causa) {
        if (causa instanceof NaoAutenticadoException) {
            aoExpirarSessao.run();
        } else {
            Dialogo.informar(this, ERRO_AO_CARREGAR,
                    causa instanceof ErroServidorException ? causa.getMessage() : null);
        }
    }

    private JPanel campoRotulado(String texto, JComponent campo) {
        JPanel painel = painel(new BorderLayout(0, ESPACO_PEQUENO));
        painel.add(new Rotulo(texto, Tema.TEXTO_CELULA), BorderLayout.NORTH);
        painel.add(campo, BorderLayout.CENTER);
        return painel;
    }

    private static JPanel painel(java.awt.LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setOpaque(false);
        return painel;
    }

    /**
     * Dados buscados ao abrir a biblioteca, para montar os filtros.
     *
     * @param todos todos os itens, de onde vêm os gêneros
     * @param categorias categorias do usuário
     */
    private record DadosIniciais(List<ItemDTO> todos, List<ResumoCategoriaDTO> categorias) {
    }
}
