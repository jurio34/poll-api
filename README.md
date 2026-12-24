# Poll API

API REST para criação de enquetes, registro de votos e apuração de resultados.

Cada enquete tem entre 2 e 5 opções e uma data de encerramento. Cada e-mail pode votar uma única vez por enquete, e os resultados são contados em tempo real.

## Stack

- **Java 25**
- **Spring Boot 4.2** (Web MVC, Data JPA, Validation)
- **PostgreSQL 17**
- **Flyway** para versionar o schema
- **Lombok**
- **JUnit 5 + Mockito** para testes unitários
- **Testcontainers** para testes de integração
- **Docker Compose** para subir o banco localmente

## Como rodar

### Pré-requisitos

- JDK 25
- Docker e Docker Compose

### 1. Subir o banco

```bash
docker compose up -d
```

Esse comando sobe um PostgreSQL em `localhost:5432` com o banco `polls_db` (usuário e senha: `postgres`).

### 2. Rodar a aplicação

```bash
./mvnw spring-boot:run
```

O Flyway aplica as migrations ao iniciar a aplicação. O Hibernate fica em modo `validate`: ele não altera o schema, só confere se as entidades batem com o banco.

A API fica disponível em `http://localhost:8080`.

### 3. Rodar os testes

```bash
./mvnw test
```

> `PollVoteIntegrationTest` sobe o contexto completo do Spring e usa Testcontainers para criar um PostgreSQL 17 próprio. Basta o Docker estar rodando, sem precisar do `docker compose up`. Para rodar só os testes unitários dos services:
>
> ```bash
> ./mvnw test -Dtest='*ServiceTest'
> ```

## Endpoints

Base path: `/api`

| Método | Rota                       | Descrição                          | Sucesso        |
|--------|----------------------------|------------------------------------|----------------|
| POST   | `/polls`                   | Cria uma enquete                   | `201 Created`  |
| GET    | `/polls/{id}`              | Busca uma enquete com suas opções  | `200 OK`       |
| POST   | `/polls/{id}/votes`        | Registra um voto                   | `201 Created`  |
| GET    | `/polls/{id}/results`      | Retorna a contagem de votos        | `200 OK`       |

### Criar enquete

`POST /api/polls`

```json
{
  "question": "Qual a melhor linguagem?",
  "closesAt": "2027-01-31T23:59:00",
  "options": ["Java", "Go", "Rust"]
}
```

Resposta:

```json
{
  "pollId": "3f1c...",
  "question": "Qual a melhor linguagem?",
  "createdAt": "2026-12-22T10:00:00",
  "closesAt": "2027-01-31T23:59:00",
  "options": [
    { "optionId": "a1b2...", "label": "Java" },
    { "optionId": "c3d4...", "label": "Go" },
    { "optionId": "e5f6...", "label": "Rust" }
  ]
}
```

Regras:
- `question`: obrigatória, até 100 caracteres
- `closesAt`: obrigatória, precisa estar no futuro
- `options`: entre 2 e 5 opções, sem repetição, cada uma com até 50 caracteres

### Votar

`POST /api/polls/{id}/votes`

```json
{
  "optionId": "a1b2...",
  "email": "usuario@exemplo.com"
}
```

### Resultados

`GET /api/polls/{id}/results`

```json
[
  { "optionId": "a1b2...", "label": "Java", "votes": 12 },
  { "optionId": "c3d4...", "label": "Go",   "votes": 7 },
  { "optionId": "e5f6...", "label": "Rust", "votes": 0 }
]
```

As opções sem voto também aparecem, com `votes: 0`.

### Erros

| Status                     | Quando                                                       |
|----------------------------|--------------------------------------------------------------|
| `400 Bad Request`          | Payload inválido, menos de 2 ou mais de 5 opções, opções repetidas |
| `404 Not Found`            | Enquete ou opção não encontrada                              |
| `409 Conflict`             | O e-mail já votou nessa enquete                              |
| `422 Unprocessable Content`| Enquete encerrada, ou opção pertencente a outra enquete      |

## Modelo de dados

```
polls (poll_id, question, created_at, closes_at)
  │
  ├── options (options_id, poll_id → polls, label)
  │
  └── votes (vote_id, poll_id → polls, options_id → options, email)
              UNIQUE (poll_id, email)
```

O schema fica em `src/main/resources/db/migration/V1__create_tables.sql`.

## Decisões de projeto e trade-offs

### Consistência em vez de desempenho na contagem de votos

Os resultados não ficam guardados em uma coluna de contador. A cada consulta, eles são calculados com um `LEFT JOIN` entre `options` e `votes`, agrupado por opção:

```sql
SELECT o.options_id, o.label, COUNT(v.vote_id)
FROM options o
LEFT JOIN votes v ON v.options_id = o.options_id
WHERE o.poll_id = :pollId
GROUP BY o.options_id, o.label
```

**Por quê:** a tabela `votes` é a única fonte de verdade. Como não existe contador separado para manter sincronizado, o resultado nunca diverge dos votos realmente gravados. Isso evita lost updates em incrementos concorrentes e dispensa lock na linha da opção a cada voto.

**Custo:** o custo da leitura cresce com o número de votos da enquete, já que cada consulta reconta tudo. Para o volume esperado esse custo é aceitável. Se as leituras virarem gargalo, dá para recorrer a cache ou a um contador materializado, abrindo mão de parte dessa garantia.

### Race condition no voto duplicado: `saveAndFlush` + constraint única

A regra "um voto por e-mail por enquete" é garantida em duas camadas:

1. **Verificação na aplicação:** `existsByPollPollIdAndEmail` rejeita logo o caso comum com `409`, sem tentar o insert.
2. **Constraint no banco:** `UNIQUE (poll_id, email)` é a garantia real. Duas requisições simultâneas do mesmo e-mail podem passar juntas pela verificação (check-then-act). Nesse caso, o banco aceita só um dos inserts.

O voto é salvo com `saveAndFlush`, e não com `save`. O `flush` força o `INSERT` a ser executado ali, dentro do `try`. Assim a `DataIntegrityViolationException` da violação da constraint é capturada no service e convertida em `409 Conflict`. Com `save`, o insert só iria para o banco no commit da transação, fora do `try`, e a violação viraria um `500`.
