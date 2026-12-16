# Zelo

Aplicativo para ajudar nas manutenções do dia a dia: carro, caixa d'água, ar-condicionado, casa etc. Futuramente também encontrará e guardará prestadores de serviço por localização.

## O que já existe (1ª etapa)

- **Cadastrar bens:** carro (placa + quilometragem atual) e bens comuns (nome + local).
- **Tarefas de manutenção** com periodicidade por **tempo** (ex.: 6 meses), por **quilometragem** (ex.: 10.000 km) ou **ambos** (vale o que vencer primeiro).
- **Registrar manutenção realizada** (data, km, custo, prestador, observação) e recalcular o próximo vencimento.
- **Painel de pendências** ordenado por urgência: `VENCIDA`, `PRÓXIMA` (até 30 dias ou 500 km) e `EM DIA`.
- **Lembretes** das tarefas vencidas/próximas por 3 canais: console, arquivo de texto e e-mail simulado. Novos canais não exigem alterar a tarefa.

## Requisitos
- Java 17+
- Maven 3.8+

## Como usar

```bash
mvn test                 # roda os testes
mvn compile exec:java    # roda a demonstração (com.zelo.Main)
```

A demonstração imprime o painel, registra uma manutenção, atualiza a quilometragem do carro, mostra o painel de novo e envia os lembretes (também gravados em `lembretes.txt`).

> No Windows, se os acentos aparecerem estranhos no console, use `chcp 65001` antes de rodar.

## Estrutura

```
src/main/java/com/zelo
├── Main.java          demonstração
├── enums/             StatusManutencao, TipoPeriodicidade
├── model/             Bem, Carro, BemComum, PrestadorServico, TarefaManutencao, Manutencao
├── repository/        Repositorio (interface) e RepositorioEmMemoria
├── service/           regras de negócio e painel
└── notificacao/       CanalLembrete (interface) e os canais
```

Dependências: `Main → service → repository / model`.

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