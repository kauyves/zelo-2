# Zelo — alterações desta etapa (material para a documentação)

Este arquivo resume **o que foi acrescentado e mudado** no projeto, para vocês montarem o `README.md`
(descrição, UML, tabela de padrões, execução) e o `IA.md`. Os trechos marcados como **rascunho** precisam ser
lidos, conferidos e ajustados pela equipe antes de entregar.

## 1. Resumo

| Parte pedida | O que foi feito |
|---|---|
| Configuração do banco de dados | Banco **SQLite** (arquivo `zelo.db`) via JDBC, criado sozinho na primeira execução. Repositórios JDBC para bens, tarefas, manutenções, prestadores e favoritos, ligados pela interface `Repositorio` que já existia. |
| Parte dos prestadores (RF06–RF09) | Categoria e nota média no prestador, criação por **Builder**, busca por distância (Haversine) com filtros combináveis atrás de uma **Facade**, favoritos com desfazer usando **Command**, exceção própria. |
| Interface | Menu de console interativo (`AppZelo` + `MenuConsole`), com tratamento de entradas inválidas sem encerrar o programa. |
| Testes | De 21 para **65 testes JUnit** (44 novos) cobrindo Haversine, busca, favoritos, banco e menu. |
| Demonstração da seção 3.3 | Classe `DemoSecao33` e opção `--demo` do menu, com os dados e resultados esperados do enunciado. |

Os serviços antigos (`BemService`, `TarefaService`, `ManutencaoService`, `PainelPendencias`, `LembreteService`)
**não foram alterados**: eles só conhecem a interface `Repositorio`, então trocar memória por banco não exigiu mexer neles.

## 2. Como executar

```bash
mvn test                                              # roda os 65 testes
mvn compile exec:java                                 # menu, dados salvos em zelo.db
mvn compile exec:java -Dexec.args="--demo"            # menu com os dados da seção 3.3 (memória, data 12/11/2026)
mvn compile exec:java -Dexec.args="--db outro.db"     # menu usando outro arquivo de banco
mvn compile exec:java -Dexec.mainClass=com.zelo.app.DemoSecao33   # demonstração sem menu
mvn compile exec:java -Dexec.mainClass=com.zelo.Main              # demonstração antiga (1ª etapa)
```

O arquivo do banco também pode ser escolhido pela variável de ambiente `ZELO_DB` ou por `-Dzelo.db=caminho`.
No Windows, se os acentos saírem estranhos: `chcp 65001`.

## 3. Arquivos

### 3.1 Alterados (5)

| Arquivo | Mudança |
|---|---|
| `pom.xml` | Dependência `org.xerial:sqlite-jdbc:3.44.1.0`; a classe principal do `exec:java` virou a propriedade `exec.mainClass` (padrão `com.zelo.app.AppZelo`). |
| `.gitignore` | Acrescentado `*.db` (o arquivo do banco não vai para o repositório). |
| `model/PrestadorServico.java` | Ganhou `categoria`, `notaMedia`, links de contato (`linkTelefone`, `linkWhatsApp`) e o `Builder`. O construtor antigo de 4 parâmetros continua funcionando (categoria `OUTRO`). |
| `model/TarefaManutencao.java` | Novo método estático `restaurar(...)`, usado pelo banco para recriar uma tarefa já salva sem recalcular o vencimento. |
| `service/PrestadorService.java` | Novo `cadastrar(PrestadorServico)` e `buscar` agora lança `PrestadorNaoEncontradoException`. |

### 3.2 Novos — código (26)

| Pacote | Arquivos |
|---|---|
| `enums` | `CategoriaServico`, `CriterioOrdenacao` |
| `exception` | `PrestadorNaoEncontradoException`, `PersistenciaException` |
| `prestadores` | `Haversine`, `FiltroBusca`, `ResultadoBusca`, `BuscaPrestadoresFacade`, `Comando`, `ComandoFavoritar`, `ComandoDesfavoritar`, `FavoritosService`, `CatalogoFavoritos`, `FavoritosEmMemoria` |
| `persistencia` | `BancoDeDados`, `RepositorioJdbc` (base), `RepositorioBemJdbc`, `RepositorioTarefaJdbc`, `RepositorioManutencaoJdbc`, `RepositorioPrestadorJdbc`, `FavoritosJdbc` |
| `app` | `ContextoZelo`, `AppZelo`, `MenuConsole`, `DadosDemonstracao`, `DemoSecao33` |

### 3.3 Novos — testes (6)

`HaversineTest`, `BuscaPrestadoresFacadeTest`, `FavoritosServiceTest`, `PrestadorServicoTest` (em `prestadores`),
`PersistenciaJdbcTest` (em `persistencia`) e `MenuConsoleTest` (em `app`).

## 4. Banco de dados

**Escolha:** SQLite com JDBC. O projeto é Java 17 de console (a pasta `legado/` com Room é de Android e não faz parte
da build), e o comentário da interface `Repositorio` já previa "SQLite/Room/JDBC". SQLite não exige instalar servidor:
o arquivo `zelo.db` é criado na primeira execução e as tabelas são criadas por `CREATE TABLE IF NOT EXISTS`
em `BancoDeDados`.

**Tabelas** (mesmos nomes e colunas dos `*Entity` do `legado/`, com `categoria` e `notaMedia` a mais em prestadores):

| Tabela | Colunas principais |
|---|---|
| `bens` | `id`, `nome`, `tipo` (`CARRO`/`COMUM`), `placa` (única), `quilometragemAtual`, `local` |
| `prestadores` | `id`, `nome`, `categoria`, `telefone`, `descricaoServico`, `endereco`, `latitude`, `longitude`, `notaMedia` (0 a 5) |
| `tarefas` | `id`, `bemId` → `bens`, `descricao`, `tipoPeriodicidade`, `intervaloMeses`, `intervaloKm`, `proximaData`, `proximaQuilometragem` |
| `manutencoes` | `id`, `tarefaId` → `tarefas`, `data`, `quilometragem`, `custo` (≥ 0), `prestadorId` → `prestadores`, `observacao` |
| `favoritos` | `ordem`, `prestadorId` → `prestadores` (único) |

Datas ficam como texto ISO (`2026-11-12`). Chaves estrangeiras ficam ligadas em toda conexão (`PRAGMA foreign_keys = ON`).

**Como a troca memória ↔ banco funciona:** `ContextoZelo.emMemoria(...)` e `ContextoZelo.comBanco(...)` montam os mesmos
services com repositórios diferentes. Menu, demo e testes usam `ContextoZelo` e não sabem qual está por baixo.

Observações técnicas para a defesa:
- O driver SQLite não implementa `getGeneratedKeys()`; o id novo é lido com `SELECT last_insert_rowid()` (em `RepositorioJdbc`).
- `salvar` faz `UPDATE` se o id existe e `INSERT` se não, então salvar de novo não duplica linha.
- Uma conexão é aberta e fechada por operação (`try-with-resources`); falhas viram `PersistenciaException`.
- O histórico do **desfazer** dos favoritos fica só em memória (vale durante a execução); os favoritos em si ficam no banco.

## 5. Prestadores (RF06–RF09)

| Requisito | Onde está |
|---|---|
| RF06 cadastrar (nome, categoria, telefone, localização, nota) | `PrestadorServico` + `Builder`, `CategoriaServico`, `PrestadorService.cadastrar` |
| RF07 prestadores num raio em km (Haversine), com contato | `Haversine`, `BuscaPrestadoresFacade.buscarProximos`, `ResultadoBusca.contato()` (telefone, link `tel:` e WhatsApp) |
| RF08 filtros combinados (nome, categoria, nota mínima, raio) e ordenação por distância ou nota | `FiltroBusca` + `BuscaPrestadoresFacade.buscar`, `CriterioOrdenacao` |
| RF09 favoritar, desfavoritar, listar e desfazer a última ação | `FavoritosService`, `Comando`, `ComandoFavoritar`, `ComandoDesfavoritar`, `CatalogoFavoritos` |

Regras: prestador sem localização não entra em busca por raio; nota fora de 0–5 e coordenadas inválidas são
rejeitadas; favoritar quem já é favorito não muda nada e não entra no histórico do desfazer; id inexistente lança
`PrestadorNaoEncontradoException`.

**Dados da seção 3.3:** as coordenadas e telefones dos 4 prestadores em `DadosDemonstracao` são **fictícios**. As
coordenadas foram calculadas para dar as distâncias esperadas a partir do ponto (-6,0010; -40,2960):
0,8 / 2,0 / 4,3 / 27,9 km. Se o professor tiver coordenadas oficiais, basta trocá-las nesse arquivo.

## 6. Interface (menu de console)

```
=== ZELO — manutenções e prestadores ===
1) Bens e manutenções      -> cadastrar carro/bem, listar, cadastrar tarefa, registrar manutenção,
                              atualizar km, ver histórico
2) Prestadores de serviço  -> cadastrar, listar, buscar (filtros), favoritar, desfavoritar,
                              listar favoritos, desfazer última ação de favorito
3) Painel de pendências
4) Enviar lembretes
0) Sair
```

Aceita vírgula ou ponto nos decimais (`4,8`), datas `dd/MM/aaaa` e Enter para pular filtros opcionais. Entradas
inválidas (número errado, placa inválida, id inexistente, categoria desconhecida...) mostram uma mensagem e voltam ao
menu; fim da entrada (Ctrl+D/Ctrl+Z) sai sem erro. Interface gráfica/web seria bônus e **não** foi feita.

## 7. Padrões de projeto — tabela para o README

| Padrão | Categoria | Problema que resolve | Classes participantes |
|---|---|---|---|
| Builder | Criação | Criar um prestador com muitos campos opcionais (categoria, telefone, endereço, localização, nota) sem construtor gigante (RF06) | `PrestadorServico.Builder`, `PrestadorServico` |
| Facade | Estrutural | Esconder atrás de uma única chamada ler cadastro + calcular distância + filtrar + ordenar (RF07/RF08) | `BuscaPrestadoresFacade` (usa `FiltroBusca`, `ResultadoBusca`, `Haversine`, `PrestadorService`) |
| Command | Comportamental | Transformar favoritar/desfavoritar em objetos que se executam e se desfazem, permitindo "desfazer a última ação" (RF09) | `Comando`, `ComandoFavoritar`, `ComandoDesfavoritar`, `FavoritosService` (invocador), `CatalogoFavoritos` (receptor) |

Cada participante principal tem o comentário `// Padrão: Nome` no código. Atende a regra de uma classe não ser a única
prova de dois padrões: Builder vive em `PrestadorServico`, Facade em `BuscaPrestadoresFacade`, Command em
`Comando*`/`FavoritosService`.

**Justificativas curtas (para a defesa oral):**
- **Builder:** o prestador tem 1 campo obrigatório e 7 opcionais; sem Builder seriam vários construtores ou um com muitos `null`. O Builder deixa a criação legível (`new Builder("X").categoria(...).notaMedia(4.8).construir()`) e valida tudo na hora de construir.
- **Facade:** o menu e os testes só querem "buscar prestadores com estes filtros". Sem a Facade, cada um teria que ler a lista, calcular Haversine, filtrar e ordenar por conta própria.
- **Command:** "desfazer" exige guardar *o que foi feito*. Cada comando sabe fazer e desfazer a própria ação, e o `FavoritosService` só mantém uma pilha deles.

**Atenção:**
- O envio de lembretes por vários canais (`CanalLembrete` + `LembreteService`, RF05) já se parece com **Observer**, mas esse trecho **não** tem o comentário `// Padrão: Observer` nem justificativa escrita. Se quiserem contá-lo (por exemplo como 4º padrão, que vale bônus), acrescentem o comentário e a justificativa — eu não alterei esses arquivos.
- As fábricas estáticas `TarefaManutencao.porTempo/porQuilometragem/porAmbos` são fábricas simples, não o *Factory Method* do GoF; não as contem como padrão sem justificar.
- O enunciado diz que a escolha dos padrões é da equipe: confirmem que concordam com Builder + Facade + Command e saibam explicar cada um.

## 8. Diagrama de classes (rascunho em Mermaid)

Cole em um visualizador Mermaid (ou exporte para imagem) e coloque no README. Mostra só o que mudou nesta etapa.

```mermaid
classDiagram
    direction LR

    class Repositorio~T~ {
        <<interface>>
        +salvar(T)
        +buscarPorId(long)
        +listarTodos()
        +remover(T)
    }
    class RepositorioEmMemoria~T~
    class RepositorioJdbc~T~ {
        <<abstract>>
    }
    class RepositorioBemJdbc
    class RepositorioTarefaJdbc
    class RepositorioManutencaoJdbc
    class RepositorioPrestadorJdbc
    class BancoDeDados {
        +abrir() Connection
    }
    Repositorio <|.. RepositorioEmMemoria
    Repositorio <|.. RepositorioJdbc
    RepositorioJdbc <|-- RepositorioBemJdbc
    RepositorioJdbc <|-- RepositorioTarefaJdbc
    RepositorioJdbc <|-- RepositorioManutencaoJdbc
    RepositorioJdbc <|-- RepositorioPrestadorJdbc
    RepositorioJdbc --> BancoDeDados

    class PrestadorServico {
        -nome
        -categoria
        -telefone
        -latitude
        -longitude
        -notaMedia
        +linkTelefone()
        +linkWhatsApp()
    }
    class Builder {
        <<Padrão: Builder>>
        +categoria()
        +telefone()
        +localizacao()
        +notaMedia()
        +construir()
    }
    PrestadorServico +-- Builder

    class BuscaPrestadoresFacade {
        <<Padrão: Facade>>
        +buscar(FiltroBusca)
        +buscarProximos(lat, lon, raioKm)
    }
    class FiltroBusca
    class ResultadoBusca
    class Haversine
    class PrestadorService
    BuscaPrestadoresFacade --> PrestadorService
    BuscaPrestadoresFacade ..> FiltroBusca
    BuscaPrestadoresFacade ..> ResultadoBusca
    BuscaPrestadoresFacade ..> Haversine
    PrestadorService --> Repositorio

    class Comando {
        <<interface · Padrão: Command>>
        +executar() boolean
        +desfazer()
    }
    class ComandoFavoritar
    class ComandoDesfavoritar
    class FavoritosService {
        <<invocador>>
        +favoritar(id)
        +desfavoritar(id)
        +desfazerUltima()
    }
    class CatalogoFavoritos {
        <<interface · receptor>>
    }
    class FavoritosEmMemoria
    class FavoritosJdbc
    Comando <|.. ComandoFavoritar
    Comando <|.. ComandoDesfavoritar
    FavoritosService o-- Comando : pilha de histórico
    ComandoFavoritar --> CatalogoFavoritos
    ComandoDesfavoritar --> CatalogoFavoritos
    CatalogoFavoritos <|.. FavoritosEmMemoria
    CatalogoFavoritos <|.. FavoritosJdbc

    class ContextoZelo {
        +emMemoria(Clock)
        +comBanco(BancoDeDados, Clock)
    }
    class MenuConsole
    MenuConsole --> ContextoZelo
    ContextoZelo --> BuscaPrestadoresFacade
    ContextoZelo --> FavoritosService
```

## 9. Rascunho para o `IA.md` (a equipe deve revisar e completar)

O enunciado exige registrar: ferramenta, pergunta feita (prompt) e o que foi aceito, alterado ou rejeitado e por quê.
Abaixo está o que a IA fez nesta etapa; **a coluna de decisão é de vocês** — preencham depois de ler e rodar o código.

**Ferramenta:** Claude (Anthropic), chat.

**Prompt (resumo do que foi pedido, com o PDF do enunciado e o `zelo-2.rar` anexados):**
> "veja minha tarefa passada e o que eu já fiz. pode fazer a parte da configuração do banco de dados, também a parte dos prestadores, uma interface e faça um arquivo com as alterações para fazer a documentação"

| O que a IA entregou | Decisão da equipe (aceito / alterado / rejeitado) e por quê |
|---|---|
| Banco SQLite via JDBC, em vez de Room (que é de Android) | _preencher_ |
| Prestador com categoria, nota e `Builder` | _preencher_ |
| Busca com Haversine e filtros atrás de uma Facade | _preencher_ |
| Favoritos com desfazer usando Command | _preencher_ |
| Menu de console | _preencher_ |
| 44 testes novos e `DemoSecao33` | _preencher_ |
| Coordenadas/telefones **fictícios** para a seção 3.3 | _preencher_ |

**Correções feitas pela própria IA durante a geração** (vale citar): o primeiro código usava `getGeneratedKeys()`, que o
driver SQLite não implementa — trocado por `last_insert_rowid()` depois que os testes falharam; um teste do menu estava
com a sequência de entradas errada e foi corrigido (o código estava certo).

Lembrete do enunciado: não colar dados pessoais reais em prompts (os telefones usados aqui são fictícios), e todos os
integrantes precisam saber explicar qualquer parte do código na defesa.

## 10. Verificação e pendências

**Verificado neste ambiente:** compilação com Java 21 (`--release 17`) e execução dos **65 testes** com o JUnit 5 e o
`sqlite-jdbc 3.44.1.0` (mesma versão do `pom.xml`), todos passando; `DemoSecao33` reproduz o painel (VENCIDA há 63 dias
com faltam 1.100 km / PRÓXIMA em 3 dias / EM DIA em 38 dias) e as buscas da seção 3.3; duas execuções reais do menu
com um arquivo `.db` mostraram os dados continuando salvos.

**Não verificado:** o ambiente não tinha acesso ao Maven Central, então **não rodei `mvn test` nem `mvn exec:java`**.
Rodem `mvn test` primeiro; se o Maven reclamar de algo, é provavelmente no `pom.xml`.

**Pendências / pontos de atenção:**
1. `Main.java` (demonstração da 1ª etapa) ainda usa os dados antigos, com data fixa de 14/12/2026. A seção 3.3 (data 12/11/2026) é reproduzida por `DemoSecao33`, por `--demo` e pelos testes.
2. A pasta `legado/` (Room/Android) continua no repositório e fora da build. Decidam se mantêm ou removem; o esquema SQLite segue as tabelas dela.
3. Os dados do painel da seção 3.3 saem num formato um pouco diferente do exemplo do enunciado (o enunciado diz que o formato é livre).
4. `README.md` ainda descreve só a 1ª etapa ("Futuramente também encontrará prestadores"): atualizem com as seções 2, 4, 5, 6, 7 e 8 deste arquivo.
5. `IA.md` está vazio no repositório: usem o rascunho da seção 9.
6. Nada foi commitado. Cada integrante precisa aparecer nos commits (quem não tem commits não é avaliado na parte de código), então combinem quem faz commit de qual parte.
