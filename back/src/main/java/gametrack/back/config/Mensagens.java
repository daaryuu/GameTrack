package gametrack.back.config;

/**
 * Centraliza as mensagens exibidas ao usuário e parâmetros globais do sistema.
 *
 * @see RF001
 * @see RF004
 * @see RNF003
 * @see RNF004
 * @see RNF005
 */
public final class Mensagens {

    public static final int TAMANHO_MINIMO_SENHA = 8;
    /** Limite do bcrypt: 72 bytes, contando o terminador que a biblioteca acrescenta. */
    public static final int TAMANHO_MAXIMO_SENHA_BYTES = 71;
    public static final int TAMANHO_MINIMO_APELIDO = 3;
    public static final int TAMANHO_MAXIMO_APELIDO = 30;
    public static final int TIMEOUT_BANCO_SEGUNDOS = 5;
    public static final int LIMITE_MAXIMO_CATALOGO = 500;
    public static final int TAMANHO_MAXIMO_TITULO = 100;
    public static final int TAMANHO_MAXIMO_GENERO = 40;
    public static final int TAMANHO_MAXIMO_DESENVOLVEDORA = 80;
    public static final int ANO_MINIMO_JOGO = 1950;
    public static final int ANO_MAXIMO_JOGO = 2100;
    public static final String APELIDO_ADMINISTRADOR = "admin";
    /** Uma sessão de jogo informada de uma vez vai até 24 horas. */
    public static final int MINUTOS_MAXIMOS_SESSAO = 1440;
    public static final int TAMANHO_MAXIMO_NOME_CATEGORIA = 40;
    public static final int TAMANHO_MAXIMO_DESCRICAO_CATEGORIA = 200;
    public static final int NOTA_MINIMA = 1;
    public static final int NOTA_MAXIMA = 5;
    public static final int TAMANHO_MAXIMO_REVIEW = 2000;

    public static final String CONTA_CADASTRADA_SUCESSO = "Conta cadastrada com sucesso!";
    public static final String SENHA_NAO_INFORMADA = "Informe a senha!";
    public static final String APELIDO_NAO_INFORMADO = "Informe o apelido!";
    public static final String APELIDO_JA_UTILIZADO = "Apelido já utilizado!";
    public static final String SENHA_TAMANHO_INVALIDO =
            "A senha deve ter no mínimo 8 caracteres!";
    public static final String SENHA_MUITO_LONGA = "A senha é longa demais!";
    public static final String APELIDO_TAMANHO_INVALIDO =
            "O apelido deve ter de 3 a 30 caracteres!";
    public static final String CORPO_INVALIDO = "Os dados enviados são inválidos.";
    public static final String ERRO_COMUNICACAO_BANCO =
            "Erro ao comunicar com o banco de dados.";

    public static final String CREDENCIAIS_INCORRETAS = "Apelido ou senha incorretos!";
    public static final String SESSAO_ENCERRADA = "Sessão encerrada.";
    public static final String USUARIO_NAO_AUTENTICADO = "Usuário não autenticado.";
    public static final String EXCLUSIVO_ADMINISTRADOR =
            "Operação exclusiva do administrador.";
    public static final String JOGO_CADASTRADO_SUCESSO = "Jogo cadastrado com sucesso!";
    public static final String JOGO_ALTERADO_SUCESSO = "Jogo alterado com sucesso!";
    public static final String JOGO_EXCLUIDO_SUCESSO = "Jogo excluído com sucesso!";
    public static final String JOGO_NAO_ENCONTRADO = "Jogo não encontrado!";
    public static final String JOGO_EM_USO =
            "Jogo em uso em bibliotecas e não pode ser excluído!";
    public static final String JOGO_DADOS_NAO_INFORMADOS = "Informe todos os dados do jogo!";
    public static final String JOGO_DADOS_LONGOS =
            "Use no máximo 100 caracteres no título, 40 no gênero e 80 na desenvolvedora!";
    public static final String JOGO_ANO_INVALIDO =
            "O ano de lançamento deve estar entre 1950 e 2100!";
    public static final String ITEM_CADASTRADO_SUCESSO = "Item cadastrado com sucesso!";
    public static final String ITEM_ALTERADO_SUCESSO = "Item alterado com sucesso!";
    public static final String ITEM_EXCLUIDO_SUCESSO = "Item excluído com sucesso!";
    public static final String ITEM_NAO_ENCONTRADO = "Item não encontrado!";
    public static final String ITEM_SEM_JOGO = "Escolha um jogo do catálogo!";
    public static final String ITEM_SEM_PLATAFORMA = "Informe a plataforma!";
    public static final String ITEM_DUPLICADO =
            "Este jogo já está na sua biblioteca nessa plataforma!";
    public static final String PLATAFORMA_INVALIDA =
            "Plataforma inválida! Use PC, NINTENDO ou PLAYSTATION.";
    public static final String STATUS_INVALIDO = "Status inválido! Use BACKLOG, SENDO_JOGADO,"
            + " CONCLUIDO, ABANDONADO ou PLATINADO.";
    public static final String ALTERACAO_VAZIA = "Informe o novo status ou o tempo jogado!";
    public static final String TEMPO_INVALIDO =
            "O tempo jogado na sessão deve ser de 0 a 1440 minutos!";
    public static final String CATEGORIA_CRIADA_SUCESSO = "Categoria criada com sucesso!";
    public static final String CATEGORIA_APLICADA_SUCESSO = "Categoria aplicada com sucesso!";
    public static final String CATEGORIA_REMOVIDA_SUCESSO = "Categoria removida do item!";
    public static final String CATEGORIA_SEM_NOME = "Informe o nome da categoria!";
    public static final String CATEGORIA_NOME_LONGO =
            "O nome da categoria deve ter no máximo 40 caracteres!";
    public static final String CATEGORIA_DESCRICAO_LONGA =
            "A descrição da categoria deve ter no máximo 200 caracteres!";
    public static final String CATEGORIA_FILTRO_INVALIDA =
            "A categoria informada no filtro deve ser numérica.";
    public static final String CATEGORIA_DUPLICADA = "Você já tem uma categoria com esse nome!";
    public static final String CATEGORIA_NAO_ENCONTRADA = "Categoria não encontrada!";
    public static final String REVIEW_SALVA_SUCESSO = "Review salva com sucesso!";
    public static final String REVIEW_ITEM_NAO_CONCLUIDO =
            "Só é possível escrever review de item concluído ou platinado!";
    public static final String REVIEW_NOTA_INVALIDA = "A nota deve ser de 1 a 5 estrelas!";
    public static final String REVIEW_NAO_INFORMADA = "Escreva a sua review!";
    public static final String REVIEW_LONGA = "A review deve ter no máximo 2000 caracteres!";
    public static final String ANO_FILTRO_INVALIDO =
            "O ano informado no filtro deve ser numérico.";
    public static final String PARAMETROS_INVALIDOS = "Os parâmetros da consulta são inválidos.";
    public static final String METODO_NAO_PERMITIDO = "Método não permitido.";
    public static final String ERRO_INESPERADO = "Erro inesperado no servidor.";
    public static final String CONFIGURACAO_NAO_ENCONTRADA =
            "Arquivo config.properties não encontrado. Copie config.example.properties para "
                    + "config.properties e preencha os dados do banco.";
    public static final String APELIDO_ADMINISTRADOR_OCUPADO =
            "O apelido admin pertence a uma conta comum. Renomeie ou exclua essa conta no banco "
                    + "para o servidor criar o administrador.";
    public static final String CONFIGURACAO_INCOMPLETA =
            "Propriedade obrigatória ausente em config.properties: ";

    private Mensagens() {
    }
}