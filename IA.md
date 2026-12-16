# Zelo — alterações da 2ª etapa (banco de dados, prestadores e interface)

Este documento descreve **como o código foi auxiliado pela IA**: o que foi acrescentado, o que foi alterado e como cada parte
funciona. Serve como base para o `README.md` (descrição, UML, tabela de padrões, execução).

## 1. Visão geral

O Zelo é um aplicativo de console em Java 17 que controla manutenções recorrentes (carro, casa, equipamentos) e
guarda prestadores de serviço com busca por localização. Nesta etapa foram acrescentados:

| Parte | Resumo |
|---|---|
| Banco de dados | SQLite (arquivo `zelo.db`) via JDBC, criado sozinho na primeira execução, com repositórios JDBC para bens, tarefas, manutenções, prestadores e favoritos. |
| Prestadores (RF06–RF09) | Categoria e nota média, criação por Builder, busca por raio (Haversine) com filtros combináveis atrás de uma Facade, favoritos com desfazer (Command) e exceção própria. |
| Interface | Menu de console interativo (`AppZelo` + `MenuConsole`) que não encerra com entrada inválida. |
| Dados da seção 3.3 | Classe `DemoSecao33` e opção `--demo` do menu, com os dados e os resultados do enunciado. |
| Testes | 65 testes JUnit (21 da 1ª etapa + 44 novos). |

Os serviços da 1ª etapa (`BemService`, `TarefaService`, `ManutencaoService`, `PainelPendencias`, `LembreteService`)
continuam como eram: eles só conhecem a interface `Repositorio`, então trocar memória por banco não exigiu mexer neles.

## 2. Como executar

```bash
mvn test                                              # roda os 65 testes
mvn compile exec:java                                 # menu, dados salvos em zelo.db
mvn compile exec:java -Dexec.args="--demo"            # menu com os dados da seção 3.3 (memória, data 12/11/2026)
mvn compile exec:java -Dexec.args="--db outro.db"     # menu usando outro arquivo de banco
mvn compile exec:java -Dexec.mainClass=com.zelo.app.DemoSecao33   # demonstração da seção 3.3, sem menu
mvn compile exec:java -Dexec.mainClass=com.zelo.Main              # demonstração da 1ª etapa
```

O arquivo do banco também pode ser escolhido pela variável de ambiente `ZELO_DB` ou por `-Dzelo.db=caminho`.
No Windows, se os acentos aparecerem errados no terminal: `chcp 65001`.

## 3. Organização em pacotes

| Pacote | Conteúdo |
|---|---|
| `com.zelo` | `Main` (demonstração da 1ª etapa, com os dados e a data fixa daquela etapa). |
| `model` | `Entidade`, `Bem`, `Carro`, `BemComum`, `TarefaManutencao`, `Manutencao`, `PrestadorServico` (com `Builder`). |
| `enums` | `TipoPeriodicidade`, `StatusManutencao`, `CategoriaServico`, `CriterioOrdenacao`. |
| `exception` | `PrestadorNaoEncontradoException`, `PersistenciaException`. |
| `repository` | `Repositorio<T>` (interface) e `RepositorioEmMemoria<T>`. |
| `persistencia` | `BancoDeDados`, `RepositorioJdbc<T>` (base), `RepositorioBemJdbc`, `RepositorioTarefaJdbc`, `RepositorioManutencaoJdbc`, `RepositorioPrestadorJdbc`, `FavoritosJdbc`. |
| `service` | `BemService`, `TarefaService`, `ManutencaoService`, `PainelPendencias`, `ItemPendencia`, `LembreteService`, `PrestadorService`. |
| `notificacao` | `CanalLembrete` (interface), `CanalConsole`, `CanalArquivo`, `CanalEmailSimulado`, `Lembrete`. |
| `prestadores` | `Haversine`, `FiltroBusca`, `ResultadoBusca`, `BuscaPrestadoresFacade`, `Comando`, `ComandoFavoritar`, `ComandoDesfavoritar`, `FavoritosService`, `CatalogoFavoritos`, `FavoritosEmMemoria`. |
| `app` | `ContextoZelo`, `AppZelo`, `MenuConsole`, `DadosDemonstracao`, `DemoSecao33`. |

A pasta `legado/` (entidades Room, de Android) continua no repositório e não faz parte da build.

## 4. Arquivos desta etapa

### 4.1 Alterados (5)

| Arquivo | O que mudou |
|---|---|
| `pom.xml` | Dependência `org.xerial:sqlite-jdbc:3.44.1.0`. A classe principal do `exec:java` virou a propriedade `exec.mainClass`, com padrão `com.zelo.app.AppZelo`. |
| `.gitignore` | Acrescentado `*.db`, para o arquivo do banco não ir ao repositório. |
| `model/PrestadorServico` | Passou a ter `categoria`, `notaMedia`, os links de contato (`linkTelefone`, `linkWhatsApp`) e o `Builder`. O construtor de 4 parâmetros continua existindo (categoria `OUTRO`, sem nota). |
| `model/TarefaManutencao` | Novo método estático `restaurar(...)`, que o banco usa para recriar uma tarefa já salva sem recalcular o vencimento. |
| `service/PrestadorService` | Novo `cadastrar(PrestadorServico)`; `buscar(id)` lança `PrestadorNaoEncontradoException` quando o id não existe. |

### 4.2 Novos — código (26)

| Pacote | Arquivos |
|---|---|
| `enums` | `CategoriaServico`, `CriterioOrdenacao` |
| `exception` | `PrestadorNaoEncontradoException`, `PersistenciaException` |
| `prestadores` | `Haversine`, `FiltroBusca`, `ResultadoBusca`, `BuscaPrestadoresFacade`, `Comando`, `ComandoFavoritar`, `ComandoDesfavoritar`, `FavoritosService`, `CatalogoFavoritos`, `FavoritosEmMemoria` |
| `persistencia` | `BancoDeDados`, `RepositorioJdbc`, `RepositorioBemJdbc`, `RepositorioTarefaJdbc`, `RepositorioManutencaoJdbc`, `RepositorioPrestadorJdbc`, `FavoritosJdbc` |
| `app` | `ContextoZelo`, `AppZelo`, `MenuConsole`, `DadosDemonstracao`, `DemoSecao33` |

### 4.3 Novos — testes (6 classes, 44 testes)

`HaversineTest` (4), `BuscaPrestadoresFacadeTest` (12), `FavoritosServiceTest` (7) e `PrestadorServicoTest` (5), em
`prestadores`; `PersistenciaJdbcTest` (8), em `persistencia`; `MenuConsoleTest` (8), em `app`.

### 4.4 Novos — documentação

`ALTERACOES.md` (este arquivo) e `IA.md` (registro do uso de IA).

## 5. Requisitos RF01–RF09 e onde estão no código

| Requisito | Onde está |
|---|---|
| RF01 cadastrar bens | `BemService.cadastrarCarro` (placa e quilometragem) e `cadastrarBemComum` (nome e local); `Carro`, `BemComum`. |
| RF02 tarefas com periodicidade por tempo, km ou ambos | `TarefaService.cadastrarPorTempo / cadastrarPorQuilometragem / cadastrarPorAmbos`; `TarefaManutencao`; `TipoPeriodicidade`. |
| RF03 registrar manutenção e recalcular o vencimento | `ManutencaoService.registrar` (data, km, custo, prestador, observação) e `historico`. |
| RF04 painel de pendências por urgência | `PainelPendencias.listar / listarUrgentes / formatar`; `StatusManutencao` (VENCIDA, PRÓXIMA até 30 dias ou 500 km, EM DIA). |
| RF05 lembretes em pelo menos 2 canais | `LembreteService` com a interface `CanalLembrete`; canais `CanalConsole`, `CanalArquivo` e `CanalEmailSimulado`. Um canal novo é uma classe nova que implementa `CanalLembrete`, sem mexer na tarefa. O menu usa console e arquivo `lembretes.txt`. |
| RF06 cadastrar prestadores | `PrestadorServico` + `Builder`, `CategoriaServico`, `PrestadorService.cadastrar`. |
| RF07 prestadores num raio, com contato | `Haversine`, `BuscaPrestadoresFacade.buscarProximos`, `ResultadoBusca.contato()`. |
| RF08 busca com filtros combinados e ordenação | `FiltroBusca`, `BuscaPrestadoresFacade.buscar`, `CriterioOrdenacao`. |
| RF09 favoritar, desfavoritar, listar e desfazer | `FavoritosService`, `Comando`, `ComandoFavoritar`, `ComandoDesfavoritar`, `CatalogoFavoritos`. |

## 6. Banco de dados

### 6.1 Configuração

O banco é **SQLite** acessado por JDBC. A classe `BancoDeDados` recebe o caminho do arquivo, cria a pasta e o arquivo se
não existirem e executa `CREATE TABLE IF NOT EXISTS` para todas as tabelas, então não há instalação nem script manual.
O arquivo padrão é `zelo.db` na pasta atual; pode ser trocado por `--db`, pela variável de ambiente `ZELO_DB` ou por
`-Dzelo.db`. `abrir()` devolve uma conexão nova com as chaves estrangeiras ligadas (`PRAGMA foreign_keys = ON`); quem
usa fecha com `try-with-resources`. A dependência está no `pom.xml` (`org.xerial:sqlite-jdbc:3.44.1.0`).

### 6.2 Tabelas

Os nomes e as colunas são os dos `*Entity` da pasta `legado/`, com `categoria` e `notaMedia` a mais em `prestadores`.

| Tabela | Colunas |
|---|---|
| `bens` | `id`, `nome`, `tipo` (`CARRO` ou `COMUM`), `placa` (única), `quilometragemAtual`, `local` |
| `prestadores` | `id`, `nome`, `categoria`, `telefone`, `descricaoServico`, `endereco`, `latitude`, `longitude`, `notaMedia` (entre 0 e 5) |
| `tarefas` | `id`, `bemId` → `bens`, `descricao`, `tipoPeriodicidade`, `intervaloMeses`, `intervaloKm`, `proximaData`, `proximaQuilometragem` |
| `manutencoes` | `id`, `tarefaId` → `tarefas`, `data`, `quilometragem`, `custo` (≥ 0), `prestadorId` → `prestadores`, `observacao` |
| `favoritos` | `ordem`, `prestadorId` → `prestadores` (único) |

As datas ficam como texto ISO (`2026-11-12`). Apagar um bem apaga suas tarefas e manutenções; apagar um prestador
mantém a manutenção e deixa `prestadorId` vazio.

### 6.3 Repositórios

`RepositorioJdbc<T>` implementa a interface `Repositorio<T>` (`salvar`, `buscarPorId`, `listarTodos`, `remover`) e as
quatro subclasses só dizem o nome da tabela e como converter objeto ↔ linha:

- `salvar` faz `UPDATE` se o id existe e `INSERT` se não; salvar de novo não duplica linha.
- O id novo é lido com `SELECT last_insert_rowid()`, porque o driver SQLite não implementa `getGeneratedKeys()`.
- `RepositorioBemJdbc` usa a coluna `tipo` para recriar `Carro` ou `BemComum`.
- `RepositorioTarefaJdbc` carrega o bem pelo repositório de bens e recria a tarefa com `TarefaManutencao.restaurar`.
- `RepositorioManutencaoJdbc` carrega a tarefa e o prestador (opcional).
- `RepositorioPrestadorJdbc` recria o prestador pelo `Builder`.
- `FavoritosJdbc` implementa `CatalogoFavoritos` (ver seção 7.4).
- Qualquer `SQLException` vira `PersistenciaException`, então os serviços não conhecem JDBC.

### 6.4 Escolha entre memória e banco

`ContextoZelo` monta os services e as ligações entre eles. `ContextoZelo.emMemoria(relogio, canais...)` usa
`RepositorioEmMemoria`; `ContextoZelo.comBanco(banco, relogio, canais...)` usa os repositórios JDBC. Menu, demonstração e
testes usam `ContextoZelo` e funcionam igual com os dois.

## 7. Prestadores (RF06–RF09)

### 7.1 Modelo

`PrestadorServico` guarda nome, `CategoriaServico`, telefone, descrição do serviço, endereço, latitude, longitude e nota
média. Só o nome é obrigatório. As regras de validação:

- nome em branco → `IllegalArgumentException`;
- nota fora do intervalo de 0 a 5 → `IllegalArgumentException`;
- latitude fora de −90 a 90 ou longitude fora de −180 a 180 → `IllegalArgumentException`.

`CategoriaServico` é um `enum` (`MECANICO`, `ENCANADOR`, `ELETRICISTA`, `DIARISTA`, `DEDETIZADOR`, `OUTRO`);
`CategoriaServico.interpretar(texto)` aceita o texto digitado com ou sem acento e em qualquer caixa.

Contato (RF07): `linkTelefone()` devolve `tel:+55…` e `linkWhatsApp()` devolve `https://wa.me/55…`, ambos vazios
quando não há telefone. O código `55` é acrescentado quando o número tem 11 dígitos ou menos.

### 7.2 Busca (RF07 e RF08)

`BuscaPrestadoresFacade` tem dois pontos de entrada:

- `buscar(FiltroBusca)`: aplica os filtros informados, todos ao mesmo tempo.
- `buscarProximos(latitude, longitude, raioKm)`: atalho do RF07, ordenado por distância.

`FiltroBusca` é um `record` imutável com nome, categoria, nota mínima, raio, ponto de busca (latitude e longitude) e
critério de ordenação; todos são opcionais, e cada `comNome`, `comCategoria`, `comNotaMinima`, `comRaioKm`,
`aPartirDe` e `ordenadoPor` devolve uma cópia com o filtro a mais. `ResultadoBusca` traz o prestador, a distância (nula
se não houve ponto) e os métodos `contato()` e `formatar()`.

Como a busca se comporta:

- A distância vem de `Haversine.distanciaKm` (raio da Terra de 6371 km).
- Nome: contém o texto, sem diferenciar maiúsculas nem acentos. Categoria: igual. Nota: maior ou igual à mínima.
- Prestador sem localização não entra em busca por raio; numa busca sem raio aparece com distância nula.
- Ordenação por `DISTANCIA` (mais perto primeiro) ou `NOTA` (maior nota primeiro); empates se resolvem pelo outro
  critério e depois pelo nome. Sem critério explícito: por distância quando há ponto de busca, por nota quando não há.
- `IllegalArgumentException` quando há raio ou ordenação por distância sem ponto de busca, ou só uma das coordenadas.
- A lista devolvida é imutável (`List.copyOf`).

### 7.3 Cadastro

`PrestadorService.cadastrar(PrestadorServico)` grava o prestador (o `Builder` monta o objeto); o cadastro simples de
4 parâmetros continua existindo. `buscar(id)` lança `PrestadorNaoEncontradoException` (que estende
`NoSuchElementException`) quando o id não existe.

### 7.4 Favoritos (RF09)

`FavoritosService` favorita, desfavorita, lista e desfaz a última ação:

- `favoritar(id)` e `desfavoritar(id)` devolvem `false` quando nada mudou (já era favorito / não era favorito) e,
  nesse caso, a ação não entra no histórico do desfazer. Id inexistente lança `PrestadorNaoEncontradoException`.
- Cada ação é um objeto `Comando` (`ComandoFavoritar`, `ComandoDesfavoritar`) com `executar()` e `desfazer()`. O serviço
  guarda os comandos que mudaram algo numa pilha; `desfazerUltima()` retira o último e o desfaz (devolve `false` se a
  pilha está vazia).
- Os favoritos ficam num `CatalogoFavoritos`: `FavoritosEmMemoria` (modo memória) ou `FavoritosJdbc` (tabela `favoritos`,
  ordem de inclusão preservada). A lista devolvida por `listar()` é uma cópia.
- A pilha do desfazer existe só durante a execução do programa; os favoritos em si ficam gravados no banco.

## 8. Interface (menu de console)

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

Comportamento da entrada:

- Decimais aceitam vírgula ou ponto (`4,8`); datas usam `dd/MM/aaaa`; Enter em campo opcional pula o filtro; Enter na
  data usa a data do relógio do aplicativo.
- Erro de uso (número inválido, data inválida, placa inválida, id inexistente, categoria desconhecida, filtro
  inconsistente) mostra uma mensagem e volta ao menu: o programa não encerra.
- Fim da entrada (Ctrl+D / Ctrl+Z) sai com a mensagem "Entrada encerrada".
- Os resultados de busca mostram nome, categoria, nota, distância e o contato para ligar.

## 9. Dados e demonstração da seção 3.3

`DadosDemonstracao.carregar(ctx)` cadastra os dados do enunciado e `DadosDemonstracao.relogioDeReferencia()` fixa a data
em 12/11/2026. `DemoSecao33` imprime o painel e as buscas; o `--demo` do menu carrega os mesmos dados.

| Item | Resultado produzido |
|---|---|
| Carro HAA-1234, troca de óleo (10.000 km ou 6 meses, última vez com 40.000 km em 10/03/2026, hoje 48.900 km) | VENCIDA, venceu há 63 dias, faltam 1.100 km |
| Caixa d'água, limpeza (6 meses, última vez 15/05/2026) | PRÓXIMA, vence em 3 dias |
| Ar-condicionado, filtro (3 meses, última vez 20/09/2026) | EM DIA, vence em 38 dias |
| Oficina do Jair / Hidráulica Souza / Eletro Lima / Mecânica Central | 0,8 / 2,0 / 4,3 / 27,9 km do ponto (−6,0010; −40,2960) |
| Mecânico, raio 10 km | só Oficina do Jair |
| Mecânico, raio 30 km, nota mínima 4,5, por distância | Oficina do Jair e depois Mecânica Central |
| Favoritar Oficina do Jair, listar, desfazer, listar | 1 item, depois lista vazia |

As coordenadas e os telefones dos quatro prestadores são **fictícios**: as coordenadas foram calculadas para dar as
distâncias do enunciado a partir do ponto de busca. Estão em `DadosDemonstracao` e podem ser trocadas lá.

## 10. Padrões de projeto

| Padrão | Categoria | Problema que resolve | Classes participantes |
|---|---|---|---|
| Builder | Criação | Criar um prestador com muitos campos opcionais (categoria, telefone, descrição, endereço, localização, nota), sem construtor com vários `null` (RF06) | `PrestadorServico.Builder`, `PrestadorServico` |
| Facade | Estrutural | Esconder atrás de uma única chamada ler o cadastro, calcular a distância, filtrar e ordenar prestadores (RF07/RF08) | `BuscaPrestadoresFacade` (usa `FiltroBusca`, `ResultadoBusca`, `Haversine`, `PrestadorService`) |
| Command | Comportamental | Tornar favoritar/desfavoritar objetos que se executam e se desfazem, para desfazer a última ação (RF09) | `Comando`, `ComandoFavoritar`, `ComandoDesfavoritar`, `FavoritosService` (invocador), `CatalogoFavoritos` (receptor) |

Cada participante principal tem o comentário `// Padrão: Nome` na linha acima da declaração da classe ou interface.
Nenhuma classe é a única prova de dois padrões: o Builder está em `PrestadorServico.Builder`, a Facade em
`BuscaPrestadoresFacade` e o Command em `Comando`, `ComandoFavoritar`, `ComandoDesfavoritar` e `FavoritosService`.

**Por que cada um:**
- **Builder:** o prestador tem 1 campo obrigatório e 7 opcionais. O Builder deixa a criação legível
  (`new Builder("X").categoria(...).notaMedia(4.8).construir()`) e valida tudo em `construir()`. Ele é usado pelo menu,
  pelo repositório JDBC (para recriar o prestador lido do banco) e pelos dados de demonstração.
- **Facade:** menu e testes só querem "buscar prestadores com estes filtros". Sem a Facade, cada um teria de listar,
  calcular o Haversine, filtrar e ordenar por conta própria.
- **Command:** desfazer exige saber *o que foi feito*. Cada comando sabe executar e desfazer a própria ação, e o
  `FavoritosService` só mantém a pilha deles, sem `if` por tipo de ação.

## 11. Qualidade do código

- **Pacotes:** organização da seção 3.
- **Encapsulamento:** atributos privados; `RepositorioEmMemoria.listarTodos`, `FavoritosEmMemoria.ids` e
  `FavoritosService.listar` devolvem cópias; os resultados da busca são imutáveis.
- **Enums:** `TipoPeriodicidade`, `StatusManutencao`, `CategoriaServico`, `CriterioOrdenacao`.
- **Exceções próprias:** `PrestadorNaoEncontradoException` e `PersistenciaException`. Entradas inválidas no menu viram
  mensagem, sem encerrar o programa.
- **Banco:** `try-with-resources` em todas as conexões e comandos; consultas com `PreparedStatement`.

## 12. Testes

65 testes JUnit 5, todos passando.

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

## 13. Como foi verificado e observações

- Compilação com Java 21 (`--release 17`) e execução dos 65 testes com JUnit 5 e `sqlite-jdbc 3.44.1.0` (a mesma versão
  do `pom.xml`): todos passam. O ambiente usado não tinha acesso ao Maven Central, então a execução foi feita com
  `javac` e o executor de console do JUnit, e não com `mvn`.
- `DemoSecao33` reproduz o painel e as buscas da seção 3.3 com os resultados da seção 9.
- Duas execuções reais do menu com o mesmo arquivo `.db` mostraram os dados continuando salvos.
- `Main` (demonstração da 1ª etapa) usa os dados e a data fixa (14/12/2026) daquela etapa; os dados da seção 3.3 são
  reproduzidos por `DemoSecao33`, por `--demo` e pelos testes.
- O formato do painel é o de `PainelPendencias.formatar()` (o enunciado deixa o formato livre).