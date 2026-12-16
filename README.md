# Zelo

Aplicativo de console em Java 17 para ajudar nas manutenções do dia a dia (carro, caixa d'água, ar-condicionado, casa etc.). Controla manutenções recorrentes, avisa quando vencem e guarda prestadores de serviço com busca por localização.

## O que já existe

**1ª etapa**
- **Cadastrar bens:** carro (placa + quilometragem atual) e bens comuns (nome + local).
- **Tarefas de manutenção** com periodicidade por **tempo** (ex.: 6 meses), por **quilometragem** (ex.: 10.000 km) ou **ambos** (vale o que vencer primeiro).
- **Registrar manutenção realizada** (data, km, custo, prestador, observação) e recalcular o próximo vencimento.
- **Painel de pendências** ordenado por urgência: `VENCIDA`, `PRÓXIMA` (até 30 dias ou 500 km) e `EM DIA`.
- **Lembretes** das tarefas vencidas/próximas por 3 canais: console, arquivo de texto e e-mail simulado. Novos canais não exigem alterar a tarefa.

**2ª etapa** (detalhes na seção "2ª etapa: banco de dados, prestadores e interface", abaixo)
- **Banco de dados SQLite** via JDBC, criado sozinho na primeira execução.
- **Prestadores de serviço** com categoria, nota e localização; busca por raio (Haversine) com filtros combináveis; favoritos com desfazer.
- **Menu de console interativo.**
- **65 testes JUnit** (21 da 1ª etapa + 44 novos).

## Requisitos
- Java 17+
- Maven 3.8+

## Como usar

```bash
mvn test                                              # roda os 65 testes
mvn compile exec:java                                 # menu, dados salvos em zelo.db
mvn compile exec:java -Dexec.args="--demo"            # menu com os dados da seção 3.3 (memória, data 12/11/2026)
mvn compile exec:java -Dexec.args="--db outro.db"     # menu usando outro arquivo de banco
mvn compile exec:java -Dexec.mainClass=com.zelo.app.DemoSecao33   # demonstração da seção 3.3, sem menu
mvn compile exec:java -Dexec.mainClass=com.zelo.Main              # demonstração da 1ª etapa
```

O arquivo do banco também pode ser escolhido pela variável de ambiente `ZELO_DB` ou por `-Dzelo.db=caminho`.

> No Windows, se os acentos aparecerem estranhos no console, use `chcp 65001` antes de rodar.

## Estrutura

```
src/main/java/com/zelo
├── Main.java          demonstração da 1ª etapa
├── app/               ContextoZelo, AppZelo, MenuConsole, DadosDemonstracao, DemoSecao33
├── enums/             TipoPeriodicidade, StatusManutencao, CategoriaServico, CriterioOrdenacao
├── exception/         PrestadorNaoEncontradoException, PersistenciaException
├── model/             Entidade, Bem, Carro, BemComum, TarefaManutencao, Manutencao, PrestadorServico
├── notificacao/       CanalLembrete (interface) e os canais
├── persistencia/      BancoDeDados, RepositorioJdbc (base) e repositórios SQLite, FavoritosJdbc
├── prestadores/       Haversine, FiltroBusca, ResultadoBusca, BuscaPrestadoresFacade, favoritos (Command)
├── repository/        Repositorio (interface) e RepositorioEmMemoria
└── service/           regras de negócio e painel
```

Dependências: `app → service → repository / model`. A pasta `legado/` (entidades Room, de Android) continua no repositório e não faz parte da build.

## Adicionando um novo canal de lembrete

```java
public class CanalSms implements CanalLembrete {
    @Override
    public void enviar(Lembrete lembrete) {
        // enviar o SMS...
    }
}

lembreteService.adicionarCanal(new CanalSms());
```

## Regras de status

| Status | Quando |
|--------|--------|
| VENCIDA | passou da data **ou** passou da km |
| PRÓXIMA | faltam até 30 dias **ou** até 500 km |
| EM DIA | o restante |

## Requisitos RF01–RF09 e onde estão no código

| Requisito | Onde está |
|---|---|
| RF01 cadastrar bens | `BemService.cadastrarCarro` (placa e quilometragem) e `cadastrarBemComum` (nome e local); `Carro`, `BemComum` |
| RF02 tarefas com periodicidade por tempo, km ou ambos | `TarefaService.cadastrarPorTempo / cadastrarPorQuilometragem / cadastrarPorAmbos`; `TarefaManutencao`; `TipoPeriodicidade` |
| RF03 registrar manutenção e recalcular o vencimento | `ManutencaoService.registrar` (data, km, custo, prestador, observação) e `historico` |
| RF04 painel de pendências por urgência | `PainelPendencias.listar / listarUrgentes / formatar`; `StatusManutencao` |
| RF05 lembretes em pelo menos 2 canais | `LembreteService` com a interface `CanalLembrete`; canais `CanalConsole`, `CanalArquivo` e `CanalEmailSimulado`. Um canal novo é uma classe nova, sem mexer na tarefa. O menu usa console e arquivo `lembretes.txt` |
| RF06 cadastrar prestadores | `PrestadorServico` + `Builder`, `CategoriaServico`, `PrestadorService.cadastrar` |
| RF07 prestadores num raio, com contato | `Haversine`, `BuscaPrestadoresFacade.buscarProximos`, `ResultadoBusca.contato()` |
| RF08 busca com filtros combinados e ordenação | `FiltroBusca`, `BuscaPrestadoresFacade.buscar`, `CriterioOrdenacao` |
| RF09 favoritar, desfavoritar, listar e desfazer | `FavoritosService`, `Comando`, `ComandoFavoritar`, `ComandoDesfavoritar`, `CatalogoFavoritos` |

## 2ª etapa: banco de dados, prestadores e interface

| Parte | Resumo |
|---|---|
| Banco de dados | SQLite (arquivo `zelo.db`) via JDBC, criado sozinho na primeira execução, com repositórios JDBC para bens, tarefas, manutenções, prestadores e favoritos |
| Prestadores (RF06–RF09) | Categoria e nota média, criação por Builder, busca por raio (Haversine) com filtros combináveis atrás de uma Facade, favoritos com desfazer (Command) e exceção própria |
| Interface | Menu de console interativo (`AppZelo` + `MenuConsole`) que não encerra com entrada inválida |
| Dados da seção 3.3 | Classe `DemoSecao33` e opção `--demo` do menu, com os dados e os resultados do enunciado |
| Testes | 65 testes JUnit (21 da 1ª etapa + 44 novos) |

Os serviços da 1ª etapa (`BemService`, `TarefaService`, `ManutencaoService`, `PainelPendencias`, `LembreteService`) continuam como eram: eles só conhecem a interface `Repositorio`, então trocar memória por banco não exigiu mexer neles.

### Banco de dados

**Configuração.** O banco é **SQLite** acessado por JDBC (`org.xerial:sqlite-jdbc:3.44.1.0`, no `pom.xml`). A classe `BancoDeDados` recebe o caminho do arquivo, cria a pasta e o arquivo se não existirem e executa `CREATE TABLE IF NOT EXISTS` para todas as tabelas, então não há instalação nem script manual. O arquivo padrão é `zelo.db` na pasta atual (ignorado pelo Git). `abrir()` devolve uma conexão nova com as chaves estrangeiras ligadas (`PRAGMA foreign_keys = ON`); quem usa fecha com `try-with-resources`.

**Tabelas.** Os nomes e as colunas são os dos `*Entity` da pasta `legado/`, com `categoria` e `notaMedia` a mais em `prestadores`.

| Tabela | Colunas |
|---|---|
| `bens` | `id`, `nome`, `tipo` (`CARRO` ou `COMUM`), `placa` (única), `quilometragemAtual`, `local` |
| `prestadores` | `id`, `nome`, `categoria`, `telefone`, `descricaoServico`, `endereco`, `latitude`, `longitude`, `notaMedia` (entre 0 e 5) |
| `tarefas` | `id`, `bemId` → `bens`, `descricao`, `tipoPeriodicidade`, `intervaloMeses`, `intervaloKm`, `proximaData`, `proximaQuilometragem` |
| `manutencoes` | `id`, `tarefaId` → `tarefas`, `data`, `quilometragem`, `custo` (≥ 0), `prestadorId` → `prestadores`, `observacao` |
| `favoritos` | `ordem`, `prestadorId` → `prestadores` (único) |

As datas ficam como texto ISO (`2026-11-12`). Apagar um bem apaga suas tarefas e manutenções; apagar um prestador mantém a manutenção e deixa `prestadorId` vazio.

**Repositórios.** `RepositorioJdbc<T>` implementa a interface `Repositorio<T>` e as quatro subclasses só dizem o nome da tabela e como converter objeto ↔ linha.
- `salvar` faz `UPDATE` se o id existe e `INSERT` se não; salvar de novo não duplica linha.
- O id novo é lido com `SELECT last_insert_rowid()`, porque o driver SQLite não implementa `getGeneratedKeys()`.
- `RepositorioBemJdbc` usa a coluna `tipo` para recriar `Carro` ou `BemComum`; `RepositorioTarefaJdbc` recria a tarefa com `TarefaManutencao.restaurar` (sem recalcular o vencimento); `RepositorioPrestadorJdbc` recria o prestador pelo `Builder`; `FavoritosJdbc` implementa `CatalogoFavoritos`.
- Qualquer `SQLException` vira `PersistenciaException`, então os serviços não conhecem JDBC.

**Memória ou banco.** `ContextoZelo` monta os services e as ligações entre eles. `ContextoZelo.emMemoria(relogio, canais...)` usa `RepositorioEmMemoria`; `ContextoZelo.comBanco(banco, relogio, canais...)` usa os repositórios JDBC. Menu, demonstração e testes usam `ContextoZelo` e funcionam igual com os dois.

### Prestadores (RF06–RF09)

**Modelo.** `PrestadorServico` guarda nome, `CategoriaServico`, telefone, descrição do serviço, endereço, latitude, longitude e nota média. Só o nome é obrigatório. Nome em branco, nota fora de 0 a 5 e coordenadas fora de −90/90 e −180/180 lançam `IllegalArgumentException`. `CategoriaServico` é um enum (`MECANICO`, `ENCANADOR`, `ELETRICISTA`, `DIARISTA`, `DEDETIZADOR`, `OUTRO`); `CategoriaServico.interpretar(texto)` aceita o texto com ou sem acento e em qualquer caixa. `linkTelefone()` devolve `tel:+55…` e `linkWhatsApp()` devolve `https://wa.me/55…` (vazios quando não há telefone).

**Busca (RF07 e RF08).** `BuscaPrestadoresFacade` tem dois pontos de entrada: `buscar(FiltroBusca)`, que aplica todos os filtros informados ao mesmo tempo, e `buscarProximos(latitude, longitude, raioKm)`, atalho do RF07 ordenado por distância. `FiltroBusca` é um `record` imutável com nome, categoria, nota mínima, raio, ponto de busca e critério de ordenação, todos opcionais. `ResultadoBusca` traz o prestador, a distância e os métodos `contato()` e `formatar()`.
- A distância vem de `Haversine.distanciaKm` (raio da Terra de 6371 km).
- Nome: contém o texto, sem diferenciar maiúsculas nem acentos. Categoria: igual. Nota: maior ou igual à mínima.
- Prestador sem localização não entra em busca por raio; numa busca sem raio aparece com distância nula.
- Ordenação por `DISTANCIA` (mais perto primeiro) ou `NOTA` (maior primeiro); empates se resolvem pelo outro critério e depois pelo nome. Sem critério explícito: por distância quando há ponto de busca, por nota quando não há.
- Raio ou ordenação por distância sem ponto de busca (ou só uma das coordenadas) lançam `IllegalArgumentException`.

**Cadastro.** `PrestadorService.cadastrar(PrestadorServico)` grava o prestador; `buscar(id)` lança `PrestadorNaoEncontradoException` (que estende `NoSuchElementException`) quando o id não existe.

**Favoritos (RF09).** `FavoritosService` favorita, desfavorita, lista e desfaz a última ação.
- `favoritar(id)` e `desfavoritar(id)` devolvem `false` quando nada mudou e, nesse caso, a ação não entra no histórico do desfazer.
- Cada ação é um objeto `Comando` com `executar()` e `desfazer()`. O serviço guarda numa pilha os comandos que mudaram algo; `desfazerUltima()` retira o último e o desfaz.
- Os favoritos ficam num `CatalogoFavoritos`: `FavoritosEmMemoria` (modo memória) ou `FavoritosJdbc` (tabela `favoritos`, ordem de inclusão preservada).
- A pilha do desfazer existe só durante a execução do programa; os favoritos em si ficam gravados no banco.

### Interface (menu de console)

`AppZelo` é o ponto de entrada e aceita `--demo` e `--db <arquivo>`. `MenuConsole` lê da entrada padrão e escreve na saída:

```
=== ZELO — manutenções e prestadores ===
1) Bens e manutenções
2) Prestadores de serviço
3) Painel de pendências
4) Enviar lembretes
0) Sair
```

| Menu | Opções |
|---|---|
| 1) Bens e manutenções | cadastrar carro · cadastrar bem comum · listar bens · cadastrar tarefa (tempo, km ou ambos) · registrar manutenção realizada · atualizar quilometragem do carro · ver histórico de uma tarefa |
| 2) Prestadores | cadastrar · listar · buscar (nome, categoria, nota mínima, ponto, raio, ordenação) · favoritar · desfavoritar · listar favoritos · desfazer última ação de favorito |

- Decimais aceitam vírgula ou ponto (`4,8`); datas usam `dd/MM/aaaa`; Enter em campo opcional pula o filtro; Enter na data usa a data do relógio do aplicativo.
- Erro de uso (número, data ou placa inválidos, id inexistente, categoria desconhecida, filtro inconsistente) mostra uma mensagem e volta ao menu: o programa não encerra.
- Fim da entrada (Ctrl+D / Ctrl+Z) sai com a mensagem "Entrada encerrada".

### Dados e demonstração da seção 3.3

`DadosDemonstracao.carregar(ctx)` cadastra os dados do enunciado e `relogioDeReferencia()` fixa a data em 12/11/2026. `DemoSecao33` imprime o painel e as buscas; o `--demo` do menu carrega os mesmos dados.

| Item | Resultado produzido |
|---|---|
| Carro HAA-1234, troca de óleo (10.000 km ou 6 meses, última vez com 40.000 km em 10/03/2026, hoje 48.900 km) | VENCIDA, venceu há 63 dias, faltam 1.100 km |
| Caixa d'água, limpeza (6 meses, última vez 15/05/2026) | PRÓXIMA, vence em 3 dias |
| Ar-condicionado, filtro (3 meses, última vez 20/09/2026) | EM DIA, vence em 38 dias |
| Oficina do Jair / Hidráulica Souza / Eletro Lima / Mecânica Central | 0,8 / 2,0 / 4,3 / 27,9 km do ponto (−6,0010; −40,2960) |
| Mecânico, raio 10 km | só Oficina do Jair |
| Mecânico, raio 30 km, nota mínima 4,5, por distância | Oficina do Jair e depois Mecânica Central |
| Favoritar Oficina do Jair, listar, desfazer, listar | 1 item, depois lista vazia |

As coordenadas e os telefones dos quatro prestadores são **fictícios**: as coordenadas foram calculadas para dar as distâncias do enunciado a partir do ponto de busca. Estão em `DadosDemonstracao` e podem ser trocadas lá.

### Testes

65 testes JUnit 5.

| Classe de teste | Testes | O que cobre |
|---|---|---|
| `TarefaManutencaoTest` | 7 | Periodicidade por tempo, km e ambos; limites de 30 dias e 500 km; validações |
| `ManutencaoServiceTest` | 6 | Registro de manutenção e recálculo do vencimento |
| `PainelPendenciasTest` | 3 | Ordenação e situação do painel |
| `LembreteServiceTest` | 5 | Lembretes em vários canais |
| `HaversineTest` | 4 | Distância zero, 1° de latitude, simetria, as 4 distâncias da seção 3.3 |
| `BuscaPrestadoresFacadeTest` | 12 | Buscas da seção 3.3, ordenação, nome sem acento, prestador sem localização, filtros inválidos |
| `FavoritosServiceTest` | 7 | Roteiro do enunciado, desfazer em sequência, ação repetida, id inexistente, cópia da lista |
| `PrestadorServicoTest` | 5 | Builder, validações, links de contato, construtor antigo, `CategoriaServico.interpretar` |
| `PersistenciaJdbcTest` | 8 | Criação do banco, dados que sobrevivem a reabrir o arquivo, painel e busca com dados do banco, favoritos, placa repetida, atualização sem duplicar, erro de gravação |
| `MenuConsoleTest` | 8 | Painel, busca, favoritos, entradas inválidas, cadastro com dados errados, registro de manutenção, fim da entrada |

Os testes foram executados com `javac` e o executor de console do JUnit, porque o ambiente usado não tinha acesso ao Maven Central: rode `mvn test` na sua máquina para confirmar. O formato do painel é o de `PainelPendencias.formatar()` (o enunciado deixa o formato livre).

## Padrões de projeto

Foram aplicados **3 padrões, um de cada categoria** (criação, estrutural e comportamental). Cada um resolve um problema concreto do app, e o código tem um comentário `// Padrão: ...` marcando onde ele está.

| Categoria | Padrão | Problema do app que resolve | Onde está implementado |
|-----------|--------|-----------------------------|------------------------|
| Criação | **Builder** | Criar um prestador com vários campos opcionais (categoria, telefone, descrição, endereço, localização, nota) sem um construtor com muitos parâmetros (RF06) | `model/PrestadorServico.java` → classe interna `PrestadorServico.Builder` |
| Estrutural | **Facade** | Esconder a complexidade de localizar, filtrar e ordenar prestadores atrás de uma única chamada (RF07/RF08) | `prestadores/BuscaPrestadoresFacade.java` |
| Comportamental | **Command** | Desfazer a última ação de favoritar/desfavoritar (RF09) | `prestadores/Comando.java`, `ComandoFavoritar.java`, `ComandoDesfavoritar.java`, `FavoritosService.java`, `CatalogoFavoritos.java` |

### Builder (criação)

- **Produto:** `PrestadorServico`. Seu construtor completo é `private`, então o objeto só nasce pelo Builder (ou pelo construtor simples de 4 parâmetros, mantido por compatibilidade).
- **Builder:** `PrestadorServico.Builder`. Só o nome é obrigatório; os métodos `categoria`, `telefone`, `descricaoServico`, `endereco`, `localizacao` e `notaMedia` devolvem o próprio Builder (encadeamento) e `construir()` cria o prestador, validando nome, nota (0 a 5) e coordenadas.
- **Quem usa:** `app/MenuConsole.java` (cadastro de prestador), `app/DadosDemonstracao.java` (dados da demonstração) e `persistencia/RepositorioPrestadorJdbc.java` (recriar o prestador a partir do banco).
- **Testes:** `PrestadorServicoTest` (`builderMontaPrestadorCompleto`, `soONomeEObrigatorio`, `rejeitaNotaECoordenadasInvalidas`).

```java
PrestadorServico p = new PrestadorServico.Builder("Oficina do Jair")
    .categoria(CategoriaServico.MECANICO)
    .telefone("(88) 99999-0000")
    .localizacao(-6.0010, -40.2960)
    .notaMedia(4.8)
    .construir();
```

### Facade (estrutural)

- **Fachada:** `BuscaPrestadoresFacade`, com `buscar(FiltroBusca)` e `buscarProximos(latitude, longitude, raioKm)`.
- **Subsistema escondido:** ler o cadastro (`PrestadorService`), calcular a distância (`Haversine`), aplicar os filtros de nome, categoria, nota mínima e raio (`FiltroBusca`), validar combinações inválidas e ordenar por distância ou nota (`CriterioOrdenacao`).
- **Quem usa:** `app/ContextoZelo.java` cria a fachada (`busca()`) e `app/MenuConsole.java` chama `ctx.busca().buscar(filtro)`. O menu não conhece `Haversine` nem a ordenação.
- **Testes:** `BuscaPrestadoresFacadeTest`.

### Command (comportamental)

| Papel no padrão | Classe |
|-----------------|--------|
| Interface do comando | `Comando` (`executar()` e `desfazer()`) |
| Comandos concretos | `ComandoFavoritar`, `ComandoDesfavoritar` |
| Receptor (quem realmente guarda os favoritos) | `CatalogoFavoritos`, implementado por `FavoritosEmMemoria` e `persistencia/FavoritosJdbc` |
| Invocador (executa e guarda o histórico em pilha) | `FavoritosService` |
| Cliente | `app/MenuConsole.java` (opções favoritar, desfavoritar e desfazer) |

Cada ação vira um objeto que sabe se executar e se desfazer. O `FavoritosService` empilha só os comandos que mudaram algo; `desfazerUltima()` tira o último da pilha e chama `desfazer()`. O histórico de desfazer vale só durante a execução do programa.

- **Testes:** `FavoritosServiceTest`.

### Outros padrões presentes no código

Estes dois não são os principais, mas aparecem no projeto e estão na lista de problemas sugeridos:

| Padrão | Problema do app | Onde está |
|--------|-----------------|-----------|
| **Observer** (comportamental) | Avisar vários canais quando uma tarefa vence (RF05) | `service/LembreteService.java` guarda a lista de canais (`adicionarCanal`) e notifica todos em `enviarLembretes()`; cada canal implementa `notificacao/CanalLembrete.java` (`CanalConsole`, `CanalArquivo`, `CanalEmailSimulado`) |
| **Template Method** (comportamental) | Todos os repositórios SQLite seguem o mesmo roteiro de salvar, buscar, listar e remover | `persistencia/RepositorioJdbc.java`: `salvar()` e os demais métodos fixam o roteiro, e as subclasses (`RepositorioBemJdbc`, `RepositorioTarefaJdbc`, `RepositorioManutencaoJdbc`, `RepositorioPrestadorJdbc`) completam os passos `tabela()`, `mapear()`, `atualizar()` e `inserir()` |
