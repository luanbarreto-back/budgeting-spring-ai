# Budgeting AI — API de orçamento com comandos de voz (Spring Boot + Spring AI)

API inteligente que entende **comandos de voz** sobre finanças pessoais. Você manda um áudio
("gastei 50 reais no mercado hoje", "quanto eu gastei esse mês?"), a aplicação transcreve,
usa IA para decidir qual função executar, cria ou consulta transações no banco e responde **em áudio**.

> Projeto feito para o Desafio de Projeto DIO — Spring Boot + Spring AI
> (trilha: <https://github.com/digitalinnovationone/dio-spring-boot-learning-track>, módulo `05-spring-ai`).

## O que o projeto faz

```
 áudio (.mp3/.wav/.m4a)
        │  POST /api/assistant/voice
        ▼
 1. TranscriptionModel ──► texto do comando
 2. ChatClient + Tool Calling ──► o modelo escolhe uma ferramenta (@Tool)
 3. Use case (registrar / consultar / saldo) ──► H2 via JPA
 4. ChatClient ──► resposta final em texto
 5. TextToSpeechModel ──► áudio MP3 devolvido ao cliente
```

O ponto central do projeto: **a IA não passa por cima da arquitetura**. As tools do modelo e os
endpoints REST chamam os **mesmos use cases**, e as regras de negócio ficam no domínio.

## Status de validação

| Parte | Situação |
|---|---|
| REST de transações (criar, listar, saldo, validações) | ✅ Testado manualmente e por testes automatizados |
| Domínio, use cases e tools (`BudgetingTools`) | ✅ Cobertos por testes automatizados (`./gradlew test`) |
| Fluxo de IA: `ChatClient`, Tool Calling, transcrição e voz (`/api/assistant/*`) | ⚠️ **Implementado, mas ainda não testado com uma chave real da OpenAI** |

O fluxo de IA depende da variável de ambiente `OPENAI_API_KEY` com uma chave válida e crédito na conta.
Sem ela, a aplicação sobe normalmente (usando um valor qualquer na variável), o REST funciona e os testes
passam, mas os endpoints `/api/assistant/text` e `/api/assistant/voice` retornam erro `502`, pois o provedor
recusa a chave. Os nomes de propriedades e as chamadas da integração com a OpenAI seguem a documentação do
Spring AI 1.1, mas podem precisar de ajustes na primeira execução com a chave real.

## Arquitetura

| Camada | Pacote | Responsabilidade |
|---|---|---|
| Domínio | `dio.budgeting.domain` | `Transaction` (record com validações), `TransactionId`, `TransactionType`, contrato `TransactionRepository` |
| Aplicação | `dio.budgeting.application` | Use cases: `CreateTransactionUseCase`, `ListTransactionsUseCase`, `GetBalanceUseCase` |
| Infraestrutura | `...infrastructure.persistence` | Adaptador JPA (`TransactionEntity`, `JpaTransactionRepository`) |
| | `...infrastructure.web` | `TransactionController` (REST), DTOs, `GlobalExceptionHandler` |
| | `...infrastructure.ai` | `BudgetingTools` (`@Tool`), `BudgetAssistant` (`ChatClient`), `VoiceAssistantService`, `AssistantController` |

## Melhoria implementada

> ✏️ **Ajuste este trecho com a SUA melhoria** (o desafio pede que a entrega reflita suas escolhas).
> Sugestão do que já vem neste projeto, para você descrever com suas palavras:

- **Validações no domínio** (valor > 0, descrição obrigatória, categoria padrão "Outros") — valem para REST *e* para a IA.
- **Nova ferramenta de consulta de saldo** (`consultarSaldo`): receitas, despesas, saldo e despesas por categoria.
- **Endpoint de texto** (`POST /api/assistant/text`) para testar o Tool Calling sem gastar com áudio.
- **Filtro de categoria sem acento/caixa** (`alimentacao` encontra `Alimentação`), útil para voz.
- **Tratamento de erros** padronizado (`ProblemDetail`), incluindo falhas do provedor de IA (HTTP 502).
- **Testes** sem depender da OpenAI (domínio, use cases, tools e REST).

## Tecnologias

Java 17+, Spring Boot 3.5, Spring AI 1.1 (`ChatClient`, Tool Calling, `TranscriptionModel`, `TextToSpeechModel`),
OpenAI (chat `gpt-4o-mini`, `whisper-1`, `gpt-4o-mini-tts`), Spring Data JPA + H2, Bean Validation, Gradle, JUnit 5.

## Como executar

Pré-requisitos: JDK 17 ou superior e uma chave da OpenAI.

```bash
# Linux / macOS
export OPENAI_API_KEY="sua_chave_aqui"
./gradlew bootRun

# Windows (PowerShell)
$env:OPENAI_API_KEY="sua_chave_aqui"
.\gradlew.bat bootRun
```

A API sobe em `http://localhost:8080`. O banco é H2 em memória (zera ao reiniciar);
o console fica em `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:budgeting`).

## Como testar o fluxo principal

**1) Sem áudio (mais barato)** *(requer `OPENAI_API_KEY` real; ainda não validado neste projeto)* — veja o arquivo `requests.http` ou:

```bash
curl -X POST http://localhost:8080/api/assistant/text \
  -H "Content-Type: application/json" \
  -d '{"message":"Gastei 35 reais de uber ontem"}'

curl -X POST http://localhost:8080/api/assistant/text \
  -H "Content-Type: application/json" \
  -d '{"message":"Quanto eu gastei esse mês?"}'
```

**2) Com áudio** *(requer `OPENAI_API_KEY` real; ainda não validado neste projeto)* — grave um comando de voz (`comando.mp3`) e envie:

```bash
curl -X POST http://localhost:8080/api/assistant/voice \
  -F "file=@comando.mp3" \
  --output resposta.mp3 -D -
```

A resposta é um MP3 (`resposta.mp3`). Os headers `X-Transcript` e `X-Answer-Text` trazem o que foi
entendido e o texto respondido (codificados em URL por causa dos acentos).

**3) REST direto** (sem IA, não precisa de chave real — já validado): `POST/GET /api/transactions` e `GET /api/transactions/balance` (veja `requests.http`).

**4) Testes automatizados** (não precisam de chave real):

```bash
./gradlew test
```

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/assistant/voice` | multipart `file` (áudio) → MP3 |
| POST | `/api/assistant/text` | `{ "message": "..." }` → `{ "answer": "..." }` |
| POST | `/api/transactions` | cria transação |
| GET | `/api/transactions?from=&to=&type=&category=` | lista (padrão: mês atual) |
| GET | `/api/transactions/balance?from=&to=` | resumo do período |

## Prints e exemplos

> ✏️ Adicione aqui prints do Postman/Insomnia/terminal e um exemplo real de áudio → resposta.

## O que aprendi

> ✏️ Escreva com suas palavras. Perguntas para guiar:
> - Qual a diferença entre chamar o modelo e usar **Tool Calling**? Quem executa a função: o modelo ou a aplicação?
> - Por que as tools chamam *use cases* em vez de acessar o repositório direto?
> - O que muda no fluxo quando o áudio vira texto antes de chegar ao modelo?
> - Que erro encontrei durante o desafio e como resolvi?

## Observações

- Chamadas aos modelos da OpenAI são pagas e exigem créditos na conta.
- Nunca coloque a chave no código ou no GitHub: use a variável de ambiente `OPENAI_API_KEY`.