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

Nenhuma outra classe precisa mudar.

## Regras de status

| Status | Quando |
|--------|--------|
| VENCIDA | passou da data **ou** passou da km |
| PRÓXIMA | faltam até 30 dias **ou** até 500 km |
| EM DIA | o restante |

Detalhes e decisões de projeto em [MUDANCAS.md](MUDANCAS.md).
