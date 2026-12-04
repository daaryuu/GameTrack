package gametrack.front.view;

import gametrack.front.cliente.CategoriaCliente;
import gametrack.front.componentes.AreaTextoComDica;
import gametrack.front.componentes.CampoTextoComDica;
import gametrack.front.componentes.Rotulo;
import gametrack.front.dto.NovaCategoriaDTO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * Formulário de criação de categoria (I_CategoriaForm). Depois de criar, mostra a mensagem de
 * sucesso (IS_CategoriaCriada) e volta à lista de categorias.
 *
 * @see RF011
 */
public class CategoriaFormView extends FormularioEmCartao {

    private static final String CATEGORIA_CRIADA = "Categoria criada com sucesso!";
    private static final int ALTURA_CAMPO = 40;
    private static final int ALTURA_DESCRICAO = 72;

    private final CategoriaCliente categorias;
    private final CampoTextoComDica campoNome =
            new CampoTextoComDica("Ex.: Para jogar com amigos");
    private final AreaTextoComDica campoDescricao =
            new AreaTextoComDica("Conte quais jogos você quer reunir nesta categoria.");

    /**
     * Monta o formulário vazio.
     *
     * @param categorias acesso às categorias, no servidor ou em memória
     */
    public CategoriaFormView(CategoriaCliente categorias) {
        super("Criar categoria", "Não foi possível criar a categoria");
        this.categorias = categorias;
        campoNome.addActionListener(evento -> confirmar());
        JPanel campos = painel(null);
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        campos.add(campo("Nome da categoria *", campoNome, ALTURA_CAMPO));
        campos.add(campo("Descrição (opcional)", campoDescricao, ALTURA_DESCRICAO));
        JPanel conteudo = painel(new BorderLayout(0, ESPACO));
        conteudo.add(new Rotulo("Criar categoria", TAMANHO_TITULO), BorderLayout.NORTH);
        conteudo.add(cartao("Informações da categoria", "* Campo obrigatório", campos),
                BorderLayout.CENTER);
        conteudo.add(botoes(FlowLayout.LEFT), BorderLayout.SOUTH);
        add(conteudo, BorderLayout.NORTH);
    }

    @Override
    void confirmar() {
        if (!podeConfirmar()) {
            return;
        }
        NovaCategoriaDTO dados = new NovaCategoriaDTO(campoNome.getText(),
                campoDescricao.getText());
        enviar(() -> {
            categorias.criar(dados);
            return dados;
        }, CATEGORIA_CRIADA);
    }
}
