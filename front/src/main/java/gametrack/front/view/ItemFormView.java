package gametrack.front.view;

import gametrack.front.cliente.ItemCliente;
import gametrack.front.cliente.JogoCliente;
import gametrack.front.componentes.CaixaOpcoes;
import gametrack.front.componentes.CampoBuscaJogo;
import gametrack.front.dto.FiltroJogoDTO;
import gametrack.front.dto.JogoDTO;
import gametrack.front.dto.NovoItemDTO;
import gametrack.front.dto.Plataforma;
import java.util.Arrays;

/**
 * Tela de cadastro de item na biblioteca (I_ItemForm). O usuário busca o jogo no catálogo
 * pelo nome e escolhe a plataforma; o item nasce com o status BackLog (RF007.3).
 *
 * @see RF007
 */
public class ItemFormView extends FormularioItem {

    private static final Textos TEXTOS = new Textos("Adicionar jogo",
            "Inclua um novo jogo na sua biblioteca.", "Adicionar jogo na biblioteca",
            "Não foi possível adicionar o jogo");
    private static final String DADOS_INCOMPLETOS =
            "Preencha o nome do jogo e selecione a plataforma para continuar.";
    private static final String JOGO_SALVO = "Jogo salvo com sucesso!";
    private static final String JOGO_ADICIONADO = "O jogo foi adicionado à sua biblioteca.";
    private static final String PADRAO_PLATAFORMA = "Selecione a plataforma";

    private final ItemCliente itens;
    private final CampoBuscaJogo campoJogo = new CampoBuscaJogo("Digite o nome do jogo");
    private final CaixaOpcoes campoPlataforma = new CaixaOpcoes();

    /**
     * Monta a tela e carrega os jogos do catálogo para as sugestões.
     *
     * @param itens acesso à biblioteca
     * @param jogos acesso ao catálogo
     */
    public ItemFormView(ItemCliente itens, JogoCliente jogos) {
        super(TEXTOS);
        this.itens = itens;
        campoPlataforma.definirOpcoes(PADRAO_PLATAFORMA,
                Arrays.stream(Plataforma.values()).map(Plataforma::rotulo).toList());
        adicionarCampo("Nome do jogo", campoJogo);
        adicionarCampo("Plataforma", campoPlataforma);
        adicionarBotoes(this::adicionarJogo);
        executar(() -> jogos.listar(FiltroJogoDTO.semFiltro()), campoJogo::definirCatalogo);
    }

    private void adicionarJogo() {
        JogoDTO jogo = campoJogo.jogoEscolhido();
        int posicao = campoPlataforma.getSelectedIndex();
        if (jogo == null || posicao <= 0) {
            informarErro(DADOS_INCOMPLETOS);
            return;
        }
        // A primeira opção da caixa é o texto "Selecione a plataforma".
        NovoItemDTO dados = new NovoItemDTO(jogo.id(), Plataforma.values()[posicao - 1]);
        executar(() -> {
            itens.cadastrar(dados);
            return dados;
        }, cadastrado -> concluir(JOGO_SALVO, JOGO_ADICIONADO));
    }
}
