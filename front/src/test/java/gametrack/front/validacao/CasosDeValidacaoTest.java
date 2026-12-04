package gametrack.front.validacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gametrack.front.Aplicacao;
import gametrack.front.componentes.Dialogo;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.Arrays;
import java.util.concurrent.Callable;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JTextArea;
import javax.swing.text.JTextComponent;
import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.ComponentFoundCondition;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.Robot;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.exception.WaitTimedOutError;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.DialogFixture;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JComboBoxFixture;
import org.assertj.swing.fixture.JTextComponentFixture;
import org.assertj.swing.image.ScreenshotTaker;
import org.assertj.swing.timing.Pause;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de validação (caixa-preta) do GameTrack, um por caso de teste do documento
 * {@code teste/Casos_de_Teste_de_Validacao.md}. Cada teste abre o aplicativo na tela de login,
 * usa as telas como o usuário, pelo mouse e pelo teclado, e confere a saída que o fluxo do
 * caso de uso define. Ao final, salva um print da janela em {@code target/validacao}.
 *
 * <p>Rodam com {@code mvn -pl front test -Pvalidacao}, com os dados em memória do aplicativo,
 * e precisam de uma tela: durante a execução, não use o mouse nem o teclado.
 *
 * @see RF001
 * @see RF002
 * @see RF011
 * @see RF012
 */
class CasosDeValidacaoTest {

    private static final long ESPERA_MS = 10_000;
    private static final String PASTA_PRINTS = "target/validacao";
    private static final String SENHA = "senha1234";
    /** Mesmo tamanho com que o aplicativo abre. */
    private static final Dimension TAMANHO_JANELA = new Dimension(880, 700);

    private Robot robot;
    private FrameFixture janela;

    @BeforeEach
    void abrirAplicativo() {
        robot = BasicRobot.robotWithNewAwtHierarchy();
        JFrame frame = GuiActionRunner.execute(() -> Aplicacao.criarJanela(new String[0]));
        janela = new FrameFixture(robot, frame);
        // O show() sem tamanho encolheria a janela ao mínimo e esconderia parte das telas.
        janela.show(TAMANHO_JANELA);
    }

    @AfterEach
    void fecharAplicativo() {
        janela.cleanUp();
    }

    @Test
    @DisplayName("CT01 - Cadastrar conta (RF001, fluxo principal)")
    void ct01CadastrarConta() {
        cadastrarConta("jogador1", SENHA);

        esperarTexto("Conta cadastrada com sucesso!");
        assertTrue(existeTexto("Entre no GameTrack"), "deveria voltar à tela de login");
        tirarPrint("CT01");
    }

    @Test
    @DisplayName("CT02 - Cadastrar conta sem senha (RF001, fluxo alternativo 1)")
    void ct02CadastrarContaSemSenha() {
        cadastrarConta("jogador2", "");

        esperarTexto("Informe a senha!");
        assertTrue(existeTexto("Crie sua conta"), "deveria manter o formulário de cadastro");
        tirarPrint("CT02");
    }

    @Test
    @DisplayName("CT03 - Cadastrar conta com apelido já usado (RF001, fluxo alternativo 2)")
    void ct03CadastrarApelidoRepetido() {
        cadastrarConta("jogador3", SENHA);
        esperarTexto("Conta cadastrada com sucesso!");

        cadastrarConta("jogador3", "outrasenha1");

        esperarTexto("Apelido já utilizado!");
        assertTrue(existeTexto("Crie sua conta"), "deveria manter o formulário de cadastro");
        tirarPrint("CT03");
    }

    @Test
    @DisplayName("CT04 - Entrar com senha incorreta (RF002, fluxo alternativo 1)")
    void ct04EntrarComSenhaIncorreta() {
        entrar("admin", "senhaerrada");

        esperarTexto("Apelido ou senha incorretos!");
        assertTrue(existeTexto("Entre no GameTrack"), "deveria manter a tela de login");
        tirarPrint("CT04");
    }

    @Test
    @DisplayName("CT05 - Criar categoria (RF011, fluxo principal)")
    void ct05CriarCategoria() {
        criarContaEEntrar("jogador5");
        clicar("Minhas Categorias");
        clicar("Nova categoria");
        campo("Nome da categoria *").enterText("Para jogar com amigos");
        campo("Descrição (opcional)").enterText("Jogos cooperativos");
        clicar("Criar categoria");

        DialogFixture mensagem = esperarJanela("Categoria criada com sucesso!");
        tirarPrint("CT05");
        mensagem.button(JButtonMatcher.withText("Ok")).click();
        esperarTexto("1 categoria criada por você");
        assertTrue(existeTexto("Para jogar com amigos"), "a lista deveria mostrar a categoria");
        tirarPrint("CT05-lista");
    }

    @Test
    @DisplayName("CT06 - Escrever review de jogo concluído (RF012, fluxo principal)")
    void ct06EscreverReview() {
        criarContaEEntrar("jogador6");
        adicionarJogo("hollow", "PC");
        clicar("Alterar jogo");
        escolher("Status", "Concluído");
        clicar("Salvar alterações");
        esperarJanela("Item alterado com sucesso!").button(JButtonMatcher.withText("Ok")).click();
        clicar("Detalhes");
        clicar("Escrever review");
        campo("Sua nota *").enterText("5");
        campo("Review *").enterText("Exploracao incrivel e chefes desafiadores.");
        clicar("Salvar review");

        DialogFixture mensagem = esperarJanela("Review salva com sucesso!");
        tirarPrint("CT06");
        mensagem.button(JButtonMatcher.withText("Ok")).click();
        esperarTexto("5 / 5");
        assertTrue(existeTexto(" · Detalhes do jogo"), "deveria voltar aos detalhes do jogo");
        assertEquals("Exploracao incrivel e chefes desafiadores.", textoDaReview());
        tirarPrint("CT06-detalhes");
    }

    private void cadastrarConta(String apelido, String senha) {
        if (!existeTexto("Crie sua conta")) {
            clicar("Cadastre-se");
        }
        preencherConta(apelido, senha);
        clicar("Cadastrar");
    }

    private void entrar(String apelido, String senha) {
        preencherConta(apelido, senha);
        clicar("Entrar no GameTrack");
    }

    private void criarContaEEntrar(String apelido) {
        cadastrarConta(apelido, SENHA);
        esperarTexto("Conta cadastrada com sucesso!");
        entrar(apelido, SENHA);
        esperarTexto("Minha biblioteca");
    }

    private void adicionarJogo(String busca, String plataforma) {
        clicar("+  Adicionar novo jogo");
        JTextComponentFixture nome = campo("Nome do jogo");
        nome.enterText(busca);
        // A primeira sugestão do catálogo já vem marcada; o Enter a escolhe.
        nome.pressAndReleaseKeys(KeyEvent.VK_ENTER);
        escolher("Plataforma", plataforma);
        clicar("Adicionar jogo na biblioteca");
        esperarJanela("Jogo salvo com sucesso!").button(JButtonMatcher.withText("Ok")).click();
        esperarTexto("1 jogo");
    }

    private void preencherConta(String apelido, String senha) {
        campo("Nome de usuário").deleteText().enterText(apelido);
        JTextComponentFixture campoSenha = campo("Senha").deleteText();
        if (!senha.isEmpty()) {
            campoSenha.enterText(senha);
        }
    }

    /** Encontra o campo visível pelo rótulo que aparece acima dele na tela. */
    private JTextComponentFixture campo(String rotulo) {
        Component alvo = robot.finder().findByLabel(janela.target(), rotulo, true);
        return new JTextComponentFixture(robot, (JTextComponent) alvo);
    }

    private void escolher(String rotulo, String opcao) {
        Component alvo = robot.finder().findByLabel(janela.target(), rotulo, true);
        new JComboBoxFixture(robot, (JComboBox<?>) alvo).selectItem(opcao);
    }

    private void clicar(String texto) {
        janela.button(JButtonMatcher.withText(texto).andShowing()).click();
    }

    private void esperarTexto(String texto) {
        Pause.pause(new ComponentFoundCondition("o texto \"" + texto + "\" aparecer",
                robot.finder(), JLabelMatcher.withText(texto).andShowing()), ESPERA_MS);
    }

    private boolean existeTexto(String texto) {
        return !robot.finder().findAll(janela.target(),
                JLabelMatcher.withText(texto).andShowing()).isEmpty();
    }

    private DialogFixture esperarJanela(String titulo) {
        try {
            return WindowFinder.findDialog(new GenericTypeMatcher<>(Dialog.class) {
                @Override
                protected boolean isMatching(Dialog dialogo) {
                    return dialogo instanceof Dialogo && dialogo.isShowing()
                            && titulo.equals(dialogo.getTitle());
                }
            }).withTimeout(ESPERA_MS).using(robot);
        } catch (WaitTimedOutError e) {
            throw new AssertionError("A janela \"" + titulo + "\" não apareceu. Janelas abertas: "
                    + janelasAbertas(), e);
        }
    }

    /** Lista as mensagens abertas, para o erro mostrar o que apareceu no lugar da esperada. */
    private static String janelasAbertas() {
        return Arrays.stream(Window.getWindows())
                .filter(Window::isShowing)
                .filter(Dialog.class::isInstance)
                .map(janela -> "\"" + ((Dialog) janela).getTitle() + "\"")
                .toList().toString();
    }

    /** Lê a review mostrada nos detalhes, numa área de texto que não pode ser editada. */
    private String textoDaReview() {
        JTextArea area = robot.finder().find(janela.target(),
                new GenericTypeMatcher<>(JTextArea.class, true) {
                    @Override
                    protected boolean isMatching(JTextArea candidata) {
                        return !candidata.isEditable();
                    }
                });
        Callable<String> leitura = area::getText;
        return GuiActionRunner.execute(leitura);
    }

    /** Salva a janela inteira, com a mensagem aberta por cima, se houver. */
    private void tirarPrint(String nome) {
        new File(PASTA_PRINTS).mkdirs();
        File arquivo = new File(PASTA_PRINTS, nome + ".png");
        arquivo.delete();
        // Só o conteúdo: a moldura do Windows tem bordas invisíveis que pegariam o fundo.
        new ScreenshotTaker().saveComponentAsPng(
                ((JFrame) janela.target()).getRootPane(), arquivo.getPath());
    }
}
