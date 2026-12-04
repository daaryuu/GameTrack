# Casos de Teste de Validação – GameTrack

Testes de validação (caixa-preta), escritos a partir dos fluxos principal e alternativos dos casos de uso do [Documento de Requisitos](../Requisitos/Documento_de_Requisitos_GameTrack.docx). Cada caso informa o que o usuário faz, os dados que ele digita e a saída que o caso de uso exige. O print mostra a saída que o sistema deu de fato na execução.

## Execução

| Item | Valor |
|---|---|
| Data da execução | 04/12/2026 |
| Forma de execução | Automática, pela classe [`CasosDeValidacaoTest`](../front/src/test/java/gametrack/front/validacao/CasosDeValidacaoTest.java), com o AssertJ Swing (seção "Como executar", no fim) |
| Ambiente | Windows 11, Java 25, aplicativo no modo em memória, que começa sem contas além do `admin` e com os 6 jogos de exemplo no catálogo |
| Resultado geral | 6 casos executados, 6 aprovados |

## Resumo

| ID | Funcionalidade | Caso de uso e fluxo | Resultado |
|---|---|---|---|
| CT01 | Cadastrar conta | RF001, fluxo principal | Aprovado |
| CT02 | Cadastrar conta sem senha | RF001, fluxo alternativo 1 | Aprovado |
| CT03 | Cadastrar conta com apelido já usado | RF001, fluxo alternativo 2 | Aprovado |
| CT04 | Entrar com senha incorreta | RF002, fluxo alternativo 1 | Aprovado |
| CT05 | Criar categoria | RF011, fluxo principal | Aprovado |
| CT06 | Escrever review de jogo concluído | RF012, fluxo principal | Aprovado |

---

## CT01 – Cadastrar conta

| Campo | Descrição |
|---|---|
| **ID** | CT01 |
| **Funcionalidade** | Cadastrar conta (RF001, fluxo principal) |
| **Pré-condição** | Aplicativo aberto na tela de login. Não existe conta com o apelido `jogador1`. |
| **Ações** | 1. Na tela de login, clicar em **Cadastre-se**.<br>2. Preencher **Nome de usuário** e **Senha**.<br>3. Clicar em **Cadastrar**. |
| **Dados de entrada** | Nome de usuário: `jogador1`<br>Senha: `senha1234` |
| **Saída esperada** | Mensagem "Conta cadastrada com sucesso!" e retorno à tela de login (I_Login). |
| **Saída obtida** | ![Print do CT01](prints/CT01.png) |
| **Resultado** | **Aprovado** |

## CT02 – Cadastrar conta sem senha

| Campo | Descrição |
|---|---|
| **ID** | CT02 |
| **Funcionalidade** | Cadastrar conta sem informar a senha (RF001, fluxo alternativo 1) |
| **Pré-condição** | Aplicativo aberto na tela de login. |
| **Ações** | 1. Na tela de login, clicar em **Cadastre-se**.<br>2. Preencher só o **Nome de usuário**, deixando a **Senha** vazia.<br>3. Clicar em **Cadastrar**. |
| **Dados de entrada** | Nome de usuário: `jogador2`<br>Senha: (vazia) |
| **Saída esperada** | Mensagem "Informe a senha!", mantendo o formulário de cadastro (I_CadastroConta). |
| **Saída obtida** | ![Print do CT02](prints/CT02.png) |
| **Resultado** | **Aprovado** |

## CT03 – Cadastrar conta com apelido já usado

| Campo | Descrição |
|---|---|
| **ID** | CT03 |
| **Funcionalidade** | Cadastrar conta com um apelido que já existe (RF001, fluxo alternativo 2) |
| **Pré-condição** | Existe uma conta com o apelido `jogador3`, criada no início do teste pelo mesmo cadastro (CT01). |
| **Ações** | 1. Na tela de login, clicar em **Cadastre-se**.<br>2. Preencher **Nome de usuário** com o apelido já cadastrado e uma **Senha**.<br>3. Clicar em **Cadastrar**. |
| **Dados de entrada** | Nome de usuário: `jogador3`<br>Senha: `outrasenha1` |
| **Saída esperada** | Mensagem "Apelido já utilizado!", mantendo o formulário de cadastro (I_CadastroConta). |
| **Saída obtida** | ![Print do CT03](prints/CT03.png) |
| **Resultado** | **Aprovado** |

## CT04 – Entrar com senha incorreta

| Campo | Descrição |
|---|---|
| **ID** | CT04 |
| **Funcionalidade** | Autenticar com credenciais incorretas (RF002, fluxo alternativo 1) |
| **Pré-condição** | Aplicativo aberto na tela de login. A conta `admin` existe, com outra senha. |
| **Ações** | 1. Preencher **Nome de usuário** e **Senha**.<br>2. Clicar em **Entrar no GameTrack**. |
| **Dados de entrada** | Nome de usuário: `admin`<br>Senha: `senhaerrada` |
| **Saída esperada** | Mensagem "Apelido ou senha incorretos!", mantendo a tela de login (I_Login). |
| **Saída obtida** | ![Print do CT04](prints/CT04.png) |
| **Resultado** | **Aprovado** |

## CT05 – Criar categoria

| Campo | Descrição |
|---|---|
| **ID** | CT05 |
| **Funcionalidade** | Criar categoria personalizada (RF011, fluxo principal) |
| **Pré-condição** | Usuário `jogador5` cadastrado e autenticado, na tela Minha biblioteca, sem categorias. |
| **Ações** | 1. Na biblioteca, clicar em **Minhas Categorias**.<br>2. Clicar em **Nova categoria**.<br>3. Preencher **Nome da categoria** e **Descrição**.<br>4. Clicar em **Criar categoria**.<br>5. Na mensagem, clicar em **Ok**. |
| **Dados de entrada** | Nome da categoria: `Para jogar com amigos`<br>Descrição: `Jogos cooperativos` |
| **Saída esperada** | Mensagem "Categoria criada com sucesso!" e, depois do Ok, a lista de categorias (I_Categorias) atualizada, com a categoria nova. |
| **Saída obtida** | Mensagem:<br>![Print do CT05](prints/CT05.png)<br>Lista atualizada:<br>![Print da lista do CT05](prints/CT05-lista.png) |
| **Resultado** | **Aprovado** |

## CT06 – Escrever review de jogo concluído

| Campo | Descrição |
|---|---|
| **ID** | CT06 |
| **Funcionalidade** | Escrever review e nota de um jogo concluído (RF012, fluxo principal) |
| **Pré-condição** | Usuário `jogador6` autenticado, com o jogo Hollow Knight na biblioteca, adicionado no início do teste na plataforma PC e com o status alterado para Concluído. |
| **Ações** | 1. Na biblioteca, clicar em **Detalhes** na linha do jogo.<br>2. Clicar em **Escrever review**.<br>3. Preencher **Sua nota** e **Review**.<br>4. Clicar em **Salvar review**.<br>5. Na mensagem, clicar em **Ok**. |
| **Dados de entrada** | Sua nota: `5`<br>Review: `Exploracao incrivel e chefes desafiadores.` |
| **Saída esperada** | Mensagem "Review salva com sucesso!" e, depois do Ok, volta aos detalhes do item (I_ItemDetalhe) mostrando a nota 5 / 5 e a review. |
| **Saída obtida** | Mensagem:<br>![Print do CT06](prints/CT06.png)<br>Detalhes do item:<br>![Print dos detalhes do CT06](prints/CT06-detalhes.png) |
| **Resultado** | **Aprovado** |

---

## Como executar

Os casos estão automatizados na classe [`CasosDeValidacaoTest`](../front/src/test/java/gametrack/front/validacao/CasosDeValidacaoTest.java), com um método por caso de teste. Cada método:
1. abre o aplicativo na tela de login;
2. faz as ações do caso pelo mouse e pelo teclado, como o usuário;
3. confere a saída esperada na interface;
4. salva os prints em `front/target/validacao`.

Para rodar, use na raiz do projeto:
```
mvn -pl front test -Pvalidacao
```
A janela do GameTrack abre e é usada sozinha por cerca de um minuto; durante esse tempo, não mexa no mouse nem no teclado. Ao final, o Maven mostra quantos casos passaram (aprovados) e quais falharam (reprovados), com o motivo de cada falha.
