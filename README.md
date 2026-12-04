# 🎮 GameTrack

Sistema usado para registrar jogos zerados, platinados ou sendo jogados pelo usuário. Também permite organizar os jogos em bibliotecas e escrever reviews sobre os mesmos.

> **Status:** todos os requisitos funcionais (RF001 a RF012) estão implementados: as contas (cadastro e login), o CRUD do catálogo de jogos, o CRUD da biblioteca do usuário, as categorias personalizadas e as reviews com nota.

## 1. Contexto do Problema e Solução

### 1.1 Problema
Ao jogar videogames, jogadores que possuem mais de uma plataforma (PC, Nintendo, PlayStation) acabam tendo bibliotecas fragmentadas, dificultando a gestão de todos os títulos adquiridos.

O jogador também perde controle sobre status de conclusão dos seus jogos, de quanto tempo investiu neles e sobretudo sobre quais jogos quer jogar em seguida.

### 1.2 Solução
O GameTrack busca solucionar esses problemas ao oferecer uma biblioteca única, atuando como centro da coleção do usuário. O jogador também pode separar os seus jogos de acordo com plataforma, gênero, status de conclusão, ou criar suas próprias categorias para organizar de acordo com o seu interesse. O sistema conta com tags especiais que o usuário pode aplicar aos jogos, como _BackLog_, _Concluído_, _Sendo Jogado_, _Abandonado_, _Platinado_. Além disso, também é possível escrever reviews e atribuir notas aos jogos concluídos ou platinados.

O sistema tem um **catálogo global** de jogos, mantido pelo administrador e compartilhado por todos os usuários. Cada usuário monta a sua **biblioteca** escolhendo jogos do catálogo e informando a plataforma em que joga.

### 1.3 Funcionalidades

Já disponíveis:
- Criar uma conta e se autenticar (RF001 e RF002)
- Consultar e filtrar o catálogo de jogos (RF004)
- Cadastrar, alterar e excluir jogos do catálogo, função do administrador (RF003, RF005 e RF006)
- Impedir a exclusão de jogo do catálogo que está na biblioteca de algum usuário (RF006.1)
- Montar a biblioteca pessoal com jogos do catálogo, informando a plataforma (RF007)
- Consultar a biblioteca, filtrando por plataforma, gênero e status (RF008)
- Alterar o status (_BackLog_, _Sendo Jogado_, _Concluído_, _Abandonado_, _Platinado_) e registrar o tempo jogado (RF009)
- Excluir jogos da biblioteca, sem tirá-los do catálogo (RF010)
- Criar categorias personalizadas, como _Jogos para jogar com os amigos_ e _Jogos difíceis_, aplicá-las aos jogos da biblioteca e filtrar a biblioteca por categoria (RF011)
- Escrever reviews e dar notas de 1 a 5 estrelas aos jogos concluídos ou platinados (RF012)

## 2. Instruções para Uso

O programa tem duas partes: o servidor, ligado ao banco de dados, e o aplicativo, que cada usuário abre. Para instalar e executar, veja as seções 3.2 e 3.3.

### 2.1 Conta
1. Na tela de login, clique em **Cadastre-se**.
2. Escolha um nome de usuário (de 3 a 30 caracteres) e uma senha (no mínimo 8 caracteres) e clique em **Cadastrar**.
3. De volta ao login, informe o nome de usuário e a senha e clique em **Entrar no GameTrack**.

Para sair da conta, clique em **Sair**, no alto da biblioteca ou do catálogo. Depois de 30 minutos sem uso, a sessão expira e o programa pede um novo login.

### 2.2 Minha biblioteca
Depois do login, o programa abre a sua biblioteca. Para ir ao catálogo, clique em **Catálogo de Jogos**, e para ir às suas categorias, em **Minhas Categorias**. Das duas telas, volte com **Minha biblioteca**.

| Ação | Como fazer |
|---|---|
| Adicionar jogo | Clique em **Adicionar novo jogo**, digite o nome e escolha o jogo na lista de sugestões, que vem do catálogo. Selecione a plataforma e clique em **Adicionar jogo na biblioteca**. O jogo entra com o status _BackLog_. O mesmo jogo pode ser adicionado de novo em outra plataforma. |
| Filtrar | Escolha a plataforma, o gênero e a categoria nas caixas e o status nos botões. A lista é atualizada na hora. |
| Ver detalhes | Clique em **Detalhes** na linha do jogo. A tela mostra plataforma, gênero, status, categoria, tempo jogado, nota e review. Para voltar, clique em **Voltar**. |
| Escrever review | Nos detalhes de um jogo com o status _Concluído_ ou _Platinado_, clique em **Escrever review**. Informe a nota, de 1 (não gostei) a 5 (excelente), escreva a review (até 2000 caracteres) e clique em **Salvar review**. Escrever de novo substitui a review anterior, que continua salva se o status mudar depois. |
| Alterar jogo | Clique em **Alterar jogo**, escolha o novo status e, se quiser, informe as horas jogadas na sessão (de 0 a 24, como `1,5`). As horas são somadas ao total. Em **Categoria (opcional)**, escolha uma das suas categorias, ou **Sem categoria** para tirar a que o jogo tem. Clique em **Salvar alterações**. |
| Excluir jogo | Clique no **X** na linha do jogo e confirme em **Excluir jogo**. O jogo sai só da sua biblioteca e continua no catálogo. |

### 2.3 Minhas categorias
A tela lista as suas categorias, com a descrição e a quantidade de jogos de cada uma. Cada jogo da biblioteca fica em no máximo uma categoria.

| Ação | Como fazer |
|---|---|
| Criar categoria | Clique em **Nova categoria**, informe o nome (até 40 caracteres) e, se quiser, uma descrição (até 200 caracteres), e clique em **Criar categoria**. Você não pode ter duas categorias com o mesmo nome. |
| Buscar | Digite parte do nome em **Buscar categoria** e clique em **Buscar**. Para ver todas de novo, apague o texto e busque outra vez. |
| Ver os jogos | Clique em **Ver jogos** na linha da categoria. A biblioteca abre filtrada por ela. |

Para colocar um jogo numa categoria, use **Alterar jogo** na biblioteca (seção 2.2).

### 2.4 Catálogo de jogos
Use os filtros de título, gênero, desenvolvedora e ano e clique em **Filtrar**. Para ver todos os jogos de novo, clique em **Limpar filtros**. Para ver o gênero, a desenvolvedora e o ano de lançamento de um jogo, clique em **Ver detalhes** na linha dele.

### 2.5 Administrador
A conta `admin` é criada pelo servidor (seção 3.2) e tem, no catálogo, as ações de manutenção:

| Ação | Como fazer |
|---|---|
| Cadastrar jogo | Clique em **Adicionar Jogo**, preencha todos os campos e clique em **Cadastrar jogo**. |
| Alterar jogo | Clique em **Alterar jogo** na linha do jogo, mude os dados e clique em **Salvar alterações**. |
| Excluir jogo | Clique no **X** na linha do jogo e confirme em **Excluir jogo**. A exclusão não pode ser desfeita. Um jogo que está na biblioteca de algum usuário não pode ser excluído. |

## 3. Instruções para DEVs

### 3.1 Pré-requisitos
- JDK 25
- Maven 3.9 ou superior
- MySQL 9.7 LTS
- VSCode, com a extensão Extension Pack for Java

### 3.2 Configuração do ambiente
1. Crie o banco e as tabelas. O script pode ser executado de novo sem apagar dados.
   - Git Bash, Linux ou macOS: `mysql -u <usuario> -p < sql/01_criar_tabelas.sql`
   - PowerShell: `cmd /c "mysql -u <usuario> -p < sql\01_criar_tabelas.sql"`

   Se o seu banco foi criado antes da descrição das categorias, rode também o `sql/02_descricao_categoria.sql`, do mesmo jeito. Ele só acrescenta a coluna que falta e também pode ser executado de novo.

   Para começar com dados de exemplo, rode o `sql/03_dados_demonstracao.sql`. Ele acrescenta ao catálogo os jogos de uma lista de 10 que ainda não estiverem lá, e a conta `maria` (senha `senha1234`), com biblioteca, categorias e reviews, sem apagar nem duplicar dados.
2. Copie `back/src/main/resources/config.example.properties` para `back/src/main/resources/config.properties`, que é ignorado pelo Git, e preencha:

   | Propriedade | Conteúdo |
   |---|---|
   | `db.url` | Endereço do banco |
   | `db.usuario` e `db.senha` | Usuário e senha do seu MySQL |
   | `admin.senha` | Senha inicial da conta `admin`, com no mínimo 8 caracteres |
   | `servidor.porta` | Porta do servidor (8080 no modelo) |
   | `sessao.expiracao.minutos` | Minutos sem uso até a sessão expirar (30 no modelo) |

   O servidor cria a conta `admin` ao iniciar, se ela não existir. Mudar `admin.senha` depois não altera a senha da conta já criada.
3. Compile e rode os testes na raiz do projeto: `mvn clean package`. Os testes não precisam do banco (veja a seção 3.5).

### 3.3 Como executar
Rode os comandos na raiz do projeto.

1. Inicie o servidor e deixe o terminal aberto. Ele está pronto quando aparece `escutando na porta`, e é encerrado com Ctrl+C.
   ```
   mvn -q -pl back compile exec:java "-Dexec.mainClass=gametrack.back.Servidor"
   ```
2. Em outro terminal, abra o aplicativo, informando o endereço do servidor.
   ```
   mvn -q -pl front compile exec:java "-Dexec.mainClass=gametrack.front.Aplicacao" "-Dexec.args=http://localhost:8080"
   ```

Para ver as telas sem servidor nem banco, rode o segundo comando sem o `-Dexec.args`. Os dados ficam em memória e somem ao fechar. Nesse modo, a conta de administrador é `admin`, com a senha `admin1234`.

### 3.4 Rotas do servidor
Os dados são trocados em JSON. As mensagens de erro e as de sucesso das gravações vêm como `{"mensagem": "..."}`.

| Método e rota | Função | Quem pode | Sucesso |
|---|---|---|---|
| `POST /usuarios` | Cadastrar conta (RF001) | Todos | 201 |
| `POST /sessoes` | Autenticar; devolve `token` e `perfil` (RF002) | Todos | 201 |
| `DELETE /sessoes` | Sair: encerra a sessão do token enviado no cabeçalho `Authorization` (RF002) | Todos | 200 |
| `GET /jogos` | Listar jogos, com os filtros `titulo`, `genero`, `desenvolvedora` e `ano` (RF004) | Autenticado | 200 |
| `POST /jogos` | Cadastrar jogo (RF003) | Administrador | 201 |
| `GET /jogos/{id}` | Buscar um jogo | Autenticado | 200 |
| `PUT /jogos/{id}` | Alterar jogo (RF005) | Administrador | 200 |
| `DELETE /jogos/{id}` | Excluir jogo (RF006) | Administrador | 200 |
| `GET /itens` | Listar os itens da própria biblioteca, com os filtros `plataforma`, `genero`, `status` e `categoria` (RF008 e RF011) | Autenticado | 200 |
| `POST /itens` | Adicionar jogo à biblioteca; corpo `{"jogoId": 5, "plataforma": "PC"}` (RF007) | Autenticado | 201 |
| `GET /itens/{id}` | Buscar um item da própria biblioteca | Autenticado | 200 |
| `PUT /itens/{id}` | Alterar o status e somar minutos jogados; corpo `{"status": "CONCLUIDO", "minutos": 90}`, com os dois campos opcionais (RF009) | Autenticado | 200 |
| `DELETE /itens/{id}` | Excluir item da biblioteca (RF010) | Autenticado | 200 |
| `PUT /itens/{id}/categoria` | Aplicar uma categoria ao item com `{"categoriaId": 2}`, ou tirar a categoria com `{"categoriaId": null}` (RF011.1) | Autenticado | 200 |
| `PUT /itens/{id}/review` | Escrever ou substituir a review de um item concluído ou platinado; corpo `{"nota": 4, "review": "Combate ágil."}`, com nota de 1 a 5 (RF012) | Autenticado | 200 |
| `GET /categorias` | Listar as próprias categorias, com a quantidade de jogos (`jogos`) de cada uma e o filtro `nome` (RF011) | Autenticado | 200 |
| `POST /categorias` | Criar categoria; corpo `{"nome": "Coop", "descricao": "Para jogar com amigos"}`, com a descrição opcional (RF011) | Autenticado | 201 |

As rotas de jogos, de itens e de categorias exigem o cabeçalho `Authorization: Bearer <token>`. As plataformas são `PC`, `NINTENDO` e `PLAYSTATION`, e os status são `BACKLOG`, `SENDO_JOGADO`, `CONCLUIDO`, `ABANDONADO` e `PLATINADO`. Cada usuário só vê e altera os próprios itens e categorias; o item ou a categoria de outro usuário é tratado como inexistente. Os itens trazem a categoria aplicada no campo `categoria` e a review nos campos `nota` e `review`; cada um fica de fora enquanto o item não o tiver.

Os erros são 400 (dados inválidos), 401 (sem autenticação ou credenciais incorretas), 403 (sem permissão), 404 (jogo, item ou categoria inexistente), 405 (método não permitido), 409 (exclusão de jogo que está em alguma biblioteca) e 500 (falha no servidor ou no banco). As sessões ficam na memória do servidor, então reiniciá-lo exige um novo login.

### 3.5 Testes e cobertura
Os testes unitários usam o **JUnit 5**, e a cobertura é medida pelo **JaCoCo**. Os testes não precisam do banco: no lugar dos repositórios JDBC, eles usam repositórios falsos, que guardam os dados em memória.

Para rodar os testes e gerar o relatório de cobertura, use na raiz do projeto:
```
mvn clean test
```
Ao final, cada módulo tem o seu relatório, que abre no navegador e mostra, classe por classe, as linhas executadas pelos testes (verde) e as que nenhum teste executou (vermelho):
- `back/target/site/jacoco/index.html`
- `front/target/site/jacoco/index.html`

#### Operações testadas
São 129 testes em 14 classes. Algumas das operações cobertas:

| Operação | Classe de teste | O que os testes conferem |
|---|---|---|
| Cadastrar conta (RF001) | `UsuarioServiceTest` | Apelido de 3 a 30 caracteres e sem repetição, senha com no mínimo 8 caracteres, senha gravada só como hash |
| Cadastrar, alterar e excluir jogo (RF003, RF005 e RF006) | `JogoServiceTest` | Só o administrador mantém o catálogo, dados obrigatórios, ano de 1950 a 2100, recusa de exclusão de jogo que está em alguma biblioteca |
| Alterar item da biblioteca (RF009) | `ItemServiceTest` | Tempo da sessão de 0 a 1440 minutos somado ao total, status válido, item de outro usuário tratado como inexistente |
| Criar categoria (RF011) | `CategoriaServiceTest` | Nome obrigatório e sem repetição para o mesmo usuário, mesmo com maiúsculas diferentes, e limites de tamanho |
| Escrever review (RF012) | `ItemServiceTest` | Só jogo concluído ou platinado, nota de 1 a 5, review obrigatória e com até 2000 caracteres |
| Rotas HTTP | `JogoRoutesTest`, `ItemRoutesTest`, `CategoriaRoutesTest` e outras | Status e corpo de cada resposta, com servidor HTTP real e sessões reais |
| Cliente HTTP do aplicativo | `ClientesHttpTest` | Método, caminho, corpo e token de cada requisição, e o tratamento dos erros do servidor |

#### Análise da cobertura
Cobertura de linhas medida pelo JaCoCo com os 129 testes:

| Módulo | Pacote | Linhas cobertas |
|---|---|---|
| Back | `services` (regras de negócio) | 98,5% |
| Back | `routes` (rotas HTTP) | 97,7% |
| Back | `controllers`, `model` e `seguranca` | 100% |
| Back | `config` | 66,7% |
| Back | `repositories` (acesso ao banco) | 2,3% |
| Back | **Total do módulo** | **75,9%** (80,2% dos desvios) |
| Front | `dto` | 92,1% |
| Front | `cliente` | 43,9% |
| Front | `view` e `componentes` (telas Swing) | cerca de 1% |
| Front | **Total do módulo** | **7,3%** |

- **Regras de negócio e rotas:** estão quase totalmente cobertas, porque concentram as regras dos requisitos. Ficaram de fora só tratamentos de situações raras: o item ser excluído no instante entre a busca e a gravação, e parâmetros de consulta mal codificados, que o próprio servidor HTTP do Java já recusa antes de chegar às rotas.
- **Configuração:** os testes leem as propriedades de um texto preparado no próprio teste; a leitura do arquivo `config.properties` acontece só quando o servidor inicia.
- **Repositórios JDBC:** a cobertura é baixa porque os testes unitários não usam o banco, de propósito, para rodar em qualquer máquina. Os comandos SQL foram conferidos de ponta a ponta, com o servidor ligado a um MySQL/MariaDB de teste, a cada requisito.
- **Telas do front:** as telas Swing não têm testes automáticos. Elas foram conferidas manualmente, seguindo o protótipo do Figma. No front, os testes se concentram no cliente HTTP, que é o contrato com o servidor; a parte não coberta do pacote `cliente` são os clientes em memória, usados só para ver as telas sem servidor.
- **Pontos de entrada:** a classe `Servidor` e a classe `Aplicacao` só montam e iniciam o sistema e não têm regra a testar.

#### Testes de validação
Os testes de validação (caixa-preta) conferem o sistema pela interface, como o usuário o usa. Os casos de teste, escritos a partir dos fluxos dos casos de uso, estão em [`teste/Casos_de_Teste_de_Validacao.md`](teste/Casos_de_Teste_de_Validacao.md), com os dados de entrada, a saída esperada, o print da saída obtida e o resultado de cada um.

Os casos são executados automaticamente pelo **AssertJ Swing**, que abre o aplicativo, clica nos botões, digita nos campos e confere as mensagens na tela. Eles ficam fora do `mvn test` comum, porque usam o mouse e o teclado, e rodam com:
```
mvn -pl front test -Pvalidacao
```
Durante a execução, de cerca de um minuto, não mexa no mouse nem no teclado. Os prints de cada caso ficam em `front/target/validacao`.

### 3.6 Como contribuir
O trabalho em equipe segue os padrões definidos na pasta [`Padrões Adotados`](Padrões%20Adotados):

| Assunto | Resumo | Documento |
|---|---|---|
| Git | A `main` só recebe mudanças por pull request. Cada requisito tem uma branch própria (`feat/rf003-cadastrar-jogo`), e outro integrante revisa antes do merge. | [Padrões de Uso do Git](Padrões%20Adotados/Padrões%20de%20Uso%20do%20Git.md) |
| Commits | Formato `:emoji: tipo(escopo): Descrição`, com o código do requisito no escopo. Exemplo: `:sparkles: feat(RF003): Cadastro de jogo no catálogo`. | [Padrões de Uso do Git](Padrões%20Adotados/Padrões%20de%20Uso%20do%20Git.md) |
| Código | 10 regras de codificação: notação de nomes, Javadoc, métodos pequenos, SOLID, exceções, SQL parametrizado, entre outras. | [Padrões de Codificação](Padrões%20Adotados/Padrões%20de%20Codificação.md) |
| Requisitos | Regras de verificação e análise aplicadas a cada requisito. | [Regras de Verificação e Análise de Requisitos](Padrões%20Adotados/Regras%20de%20Verificação%20e%20Análise%20de%20Requisitos.md) |

### 3.7 Acompanhamento das tarefas
As tarefas estão no quadro Kanban do projeto, na aba **Projects** do repositório. Cada tarefa é uma issue cujo nome começa com o código do requisito (por exemplo, `[RF003] Cadastrar jogo no catálogo`). A tarefa vai para **Desenvolvendo** ao ser iniciada, passa por **Teste de Sistema** e termina em **Finalizado**.

## 4. Tecnologias
- Frontend:
  - Swing
- Backend:
  - Java 25, com o servidor HTTP do próprio JDK
  - JDBC, com o MySQL Connector/J
  - bcrypt, para o hash das senhas
- Banco de Dados:
  - MySQL 9.7 LTS
- Comunicação entre frontend e backend:
  - HTTP e JSON, com o Gson
- Build e testes:
  - Maven, JUnit, JaCoCo (cobertura dos testes) e AssertJ Swing (testes de validação pela interface)
- IDE:
  - VSCode
- Versionamento e gestão:
  - Git e GitHub (issues, pull requests e Projects)

## 5. Organização do Projeto

### 5.1 Estrutura de pastas

O projeto é um Maven com dois módulos, `back` (servidor Java) e `front` (interface Swing).

```
GameTrack/
├── README.md
├── .gitignore
├── pom.xml                        Projeto Maven pai
├── back/                          Servidor Java
│   ├── pom.xml
│   └── src/
│       ├── main/java/gametrack/back/   routes, controllers, services, repositories,
│       │                               model, config, seguranca
│       ├── main/resources/             config.example.properties
│       └── test/java/gametrack/back/   Testes
├── front/                         Interface Swing
│   ├── pom.xml
│   └── src/
│       ├── main/java/gametrack/front/  view, componentes, cliente, dto
│       └── test/java/gametrack/front/  Testes
├── sql/                           Scripts do banco de dados (MySQL)
├── teste/                         Casos de teste de validação, com os prints da execução
├── docs/
│   └── diagramas/                 Diagramas de classes, de pacotes, de sequência e de implantação
├── Requisitos/                    Documento de requisitos
└── Padrões Adotados/              Regras e padrões da equipe
    └── registros/                 Revisões de requisitos, por data
```

Os pacotes internos de cada módulo estão no diagrama de pacotes (seção 5.3). A documentação completa do sistema está em [`Requisitos/Documento_de_Requisitos_GameTrack.docx`](Requisitos/Documento_de_Requisitos_GameTrack.docx), com os requisitos funcionais e não funcionais, a rastreabilidade entre telas e requisitos, o protótipo no Figma e o dicionário de dados.

### 5.2 Diagrama de classes do domínio

Principais classes do domínio, com atributos, relacionamentos e multiplicidades.

![Diagrama de classes do domínio](docs/diagramas/diagrama_de_classes.png)

### 5.3 Diagrama de pacotes

Organização das pastas do projeto e dependências entre os pacotes do front (Swing) e do back (Java).

![Diagrama de pacotes](docs/diagramas/diagrama_de_pacotes.png)

### 5.4 Diagramas de sequência

Cada diagrama mostra a ordem das chamadas entre tela, cliente, controller, service, repository e banco para executar uma funcionalidade. Os requisitos RF003 a RF006 correspondem ao CRUD do catálogo de jogos, e os RF007 a RF010, ao CRUD da biblioteca do usuário.

#### 5.4.1 Catálogo de jogos

**RF003 – Cadastrar jogo no catálogo**

![Diagrama de sequência do RF003 – Cadastrar jogo no catálogo](docs/diagramas/sequencia/RF003_cadastrar_jogo.png)

**RF004 – Listar jogos do catálogo**

![Diagrama de sequência do RF004 – Listar jogos do catálogo](docs/diagramas/sequencia/RF004_listar_jogos.png)

**RF005 – Alterar jogo do catálogo**

![Diagrama de sequência do RF005 – Alterar jogo do catálogo](docs/diagramas/sequencia/RF005_alterar_jogo.png)

**RF006 – Excluir jogo do catálogo**

![Diagrama de sequência do RF006 – Excluir jogo do catálogo](docs/diagramas/sequencia/RF006_excluir_jogo.png)

#### 5.4.2 Biblioteca do usuário

**RF007 – Cadastrar item na biblioteca**

![Diagrama de sequência do RF007 – Cadastrar item na biblioteca](docs/diagramas/sequencia/RF007_cadastrar_item.png)

**RF008 – Consultar itens da biblioteca**

![Diagrama de sequência do RF008 – Consultar itens da biblioteca](docs/diagramas/sequencia/RF008_consultar_itens.png)

**RF009 – Alterar item da biblioteca**

![Diagrama de sequência do RF009 – Alterar item da biblioteca](docs/diagramas/sequencia/RF009_alterar_item.png)

**RF010 – Excluir item da biblioteca**

![Diagrama de sequência do RF010 – Excluir item da biblioteca](docs/diagramas/sequencia/RF010_excluir_item.png)

### 5.5 Diagrama de implantação

Mostra as máquinas em que o sistema é instalado, o que roda em cada uma e como elas se comunicam. É a implantação planejada; no desenvolvimento, tudo roda no mesmo computador.

![Diagrama de implantação](docs/diagramas/diagrama_de_implantacao.png)

| Dispositivo | Quantidade | Ambiente de execução | O que fica instalado |
|---|---|---|---|
| Computador do usuário (Windows, Linux ou macOS) | 1 ou mais | JVM (Java 25) | `gametrack-front.jar`: telas Swing e cliente HTTP (pacotes view, componentes, cliente e dto) |
| Servidor de aplicação (Windows, Linux ou macOS) | 1 | JVM (Java 25) | `gametrack-back.jar`: API HTTP (pacotes routes, controllers, services, repositories, model, seguranca e config) e `config.properties` |
| Servidor de banco de dados | 1 | MySQL 9.7 LTS | Banco `gametrack`, com as tabelas `Usuario`, `Jogo`, `Categoria` e `ItemBiblioteca`, criado por `sql/01_criar_tabelas.sql` |

| Comunicação | Protocolo | Porta padrão |
|---|---|---|
| Aplicativo ↔ servidor de aplicação | HTTP, com dados em JSON | TCP 8080 |
| Servidor de aplicação ↔ banco de dados | JDBC sobre TCP | TCP 3306 |

- O aplicativo não acessa o banco; toda operação passa pelo servidor de aplicação. Por isso, só a porta 8080 precisa ficar acessível aos computadores dos usuários, e a 3306 deve aceitar apenas conexões do servidor de aplicação.
- O `config.properties` é lido na inicialização do servidor. Guarda o endereço e o acesso do banco (`db.url`, `db.usuario` e `db.senha`), a porta, a senha inicial do administrador e o tempo de expiração da sessão, e não é versionado.
- O Java 25 e o MySQL 9.7 LTS atendem ao RNF008.
- O HTTP não é criptografado. O sistema deve ser usado em uma rede local confiável; para uma rede aberta, seria preciso acrescentar HTTPS.
