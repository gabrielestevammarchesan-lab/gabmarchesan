# API de Orçamento com Spring AI

API de orçamento pessoal que entende **comandos de voz**. Você envia um áudio como *"gastei 25 reais no mercado"*. A API transcreve o áudio, usa IA para entender o pedido, registra ou consulta as transações no banco de dados e responde **em áudio**.

Projeto desenvolvido no Desafio de Projeto de Spring AI da DIO, a partir do [projeto base da trilha](https://github.com/digitalinnovationone/dio-spring-boot-learning-track/tree/main/05-spring-ai).

## Como funciona

```
Áudio (m4a/mp3)
   │
   ▼
TranscriptionModel (whisper-1)       → transforma o áudio em texto
   │
   ▼
ChatClient (gpt-4o-mini)             → entende a intenção do comando
   │  Tool Calling
   ├── persist-transaction           → registra um gasto
   ├── list-transactions-by-category → lista gastos de uma categoria
   └── summarize-spending            → resumo por categoria + total   (NOVO)
   │
   ▼
TextToSpeechModel (gpt-4o-mini-tts)  → transforma a resposta em áudio MP3
```

O código segue uma arquitetura em camadas. A IA não acessa o banco de dados diretamente: ela só chama os **casos de uso** da aplicação, que são os mesmos usados pelos endpoints REST.

- `domain`: entidades, regras de negócio e contrato do repositório
- `application`: casos de uso, que também são expostos como ferramentas (`@Tool`) para a IA
- `infrastructure`: endpoints HTTP e persistência com JPA

## Melhorias implementadas

### 1. Nova ferramenta de IA: resumo de gastos
Criei o caso de uso `SummarizeSpendingUseCase`, que soma os gastos de cada categoria e o total geral. Ele foi registrado como ferramenta no `ChatClient`, então agora dá para perguntar por voz *"quanto eu gastei no total?"* ou *"em que eu mais gastei?"*.

O mesmo resumo também ficou disponível pelo endpoint REST `GET /transactions/summary`.

### 2. Validações antes de salvar
A entidade `Transaction` agora recusa transações com:
- descrição vazia;
- valor menor ou igual a zero;
- categoria ausente.

Pela API REST, a resposta é **400 Bad Request** com uma mensagem clara (`ProblemDetail`). Pelo fluxo de voz, o Spring AI devolve a mensagem de erro para o modelo, e o assistente explica o problema para a pessoa usuária.

### 3. Correção na conversão de valores
Os valores são guardados em **centavos**, mas a resposta mostrava o número sem converter: R$ 25,00 aparecia como `2500.0`. Agora a conversão é feita corretamente (`2500` → `25.0`).

### 4. Novas categorias e prompt melhorado
- Novas categorias: `RESTAURANT`, `LEISURE` e `OTHER`, usada quando nenhuma outra serve.
- O prompt do sistema agora explica a regra dos centavos, quando usar o resumo, como tratar erros e pede respostas curtas e sem formatação, já que elas viram áudio.
- O prompt passou a ser lido em UTF-8, para não corromper os acentos no Windows.

### 5. Testes unitários
Testes que rodam **sem chave da OpenAI e sem banco de dados**:
- `TransactionTest`: regras de validação;
- `SummarizeSpendingUseCaseTest`: soma por categoria e total, usando um repositório em memória;
- `TransactionOutputTest`: conversão de centavos para reais.

## Tecnologias

- Java 25
- Spring Boot 4
- Spring AI 2 (OpenAI: `gpt-4o-mini`, `whisper-1`, `gpt-4o-mini-tts`)
- Spring Data JPA + MySQL
- Docker Compose
- Lombok
- JUnit 5 + AssertJ
- Gradle

## Como executar

Pré-requisitos: **JDK 25**, **Docker** e uma **chave da API da OpenAI**.

1. Defina a chave da OpenAI:
   ```bash
   # Linux/macOS
   export OPENAI_API_KEY="sua_chave"
   # Windows (PowerShell)
   $env:OPENAI_API_KEY="sua_chave"
   ```
2. Suba a aplicação. O MySQL sobe sozinho pelo Docker Compose:
   ```bash
   ./gradlew bootRun
   ```
3. A API fica disponível em `http://localhost:8080`.

## Como testar

### Testes unitários (não precisam de chave nem de banco)
```bash
./gradlew test --tests "*Test"
```

### Endpoints REST

Criar uma transação (o `amount` é em **centavos**):
```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description": "Mercado", "category": "GROCERIES", "amount": 2500}'
```

Listar por categoria:
```bash
curl http://localhost:8080/transactions/GROCERIES
```

Resumo de gastos (**novo**):
```bash
curl http://localhost:8080/transactions/summary
```
```json
{
  "categories": [
    { "category": "GROCERIES", "total": 25.0 },
    { "category": "PHARMA", "total": 40.0 }
  ],
  "total": 65.0
}
```

Validação (**novo**). Este pedido com valor zero:
```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description": "Mercado", "category": "GROCERIES", "amount": 0}'
```
retorna `400 Bad Request`:
```json
{
  "title": "Transação inválida",
  "status": 400,
  "detail": "O valor da transação deve ser maior que zero"
}
```

### Fluxo principal por voz

Envie um áudio e salve a resposta em MP3. Há áudios de exemplo em `src/test/resources/audio`.
```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@src/test/resources/audio/recording-1.m4a" \
  --output resposta.mp3
```

Sugestões de frases para gravar:
- *"Gastei 32 reais na farmácia."*
- *"Quanto eu gastei com mercado?"*
- *"Quanto eu gastei no total?"* (usa a nova ferramenta de resumo)

## O que aprendi

- Como o **Tool Calling** liga a IA ao código: o modelo não executa nada sozinho, ele escolhe qual método `@Tool` chamar e com quais parâmetros.
- Que manter a IA "do lado de fora" do domínio, chamando só casos de uso, deixa as regras de negócio protegidas. A validação que criei vale tanto para a API REST quanto para os comandos de voz.
- Que o prompt do sistema faz muita diferença: deixar claro que os valores são em centavos e que a resposta vira áudio melhora muito o resultado.
- Que escrever testes para as regras de negócio, sem depender da OpenAI, deixa o projeto mais fácil de evoluir.
