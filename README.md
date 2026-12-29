# Livraria API

[![CI](https://github.com/JobsonSenaPE/livraria/actions/workflows/ci.yml/badge.svg)](https://github.com/JobsonSenaPE/livraria/actions/workflows/ci.yml)

API REST para cadastro e consulta de categorias e livros, desenvolvida em Java 17 com Spring Boot, Spring Data JPA, PostgreSQL, Flyway, Swagger/OpenAPI e testes automatizados.

> Projeto de portfólio e estudos, criado para praticar desenvolvimento backend, modelagem relacional, DTOs, validação, segurança e persistência.

## Funcionalidades

- CRUD completo de categorias e livros.
- Busca de categorias por nome.
- Listagem paginada de livros, com filtro por categoria ou termo em título/autor.
- Validação de entrada com mensagens por campo.
- Regras de negócio:
  - nome de categoria único, sem diferenciar maiúsculas/minúsculas;
  - livro sempre vinculado a uma categoria existente;
  - categoria com livros não pode ser excluída.
- Leitura pública e escrita autenticada com HTTP Basic e perfil `ADMIN`.
- Tratamento global de erros com respostas JSON consistentes.
- Migrações de banco com Flyway.
- Swagger/OpenAPI e health check do Actuator.
- Testes unitários e de integração com JUnit, Mockito e MockMvc.

## Tecnologias

- Java 17
- Spring Boot 4.0.6
- Spring Web MVC
- Spring Data JPA
- Spring Security
- Bean Validation
- Flyway
- PostgreSQL
- H2 para desenvolvimento e testes
- springdoc-openapi
- Maven Wrapper
- Docker Compose
- JUnit 5 e Mockito

## Como executar com Docker Compose

Pré-requisito: Docker com Compose.

```bash
git clone https://github.com/JobsonSenaPE/livraria.git
cd livraria
cp .env.example .env
```

Edite o `.env` e troque todas as senhas de exemplo. Depois:

```bash
docker compose up --build -d
docker compose ps
```

Acesse:

- API: <http://localhost:8080/api/categorias>
- Swagger: <http://localhost:8080/swagger-ui.html>
- Health check: <http://localhost:8080/actuator/health>

As operações de escrita usam o usuário definido em `LIVRARIA_ADMIN_USERNAME` e a senha definida em `LIVRARIA_ADMIN_PASSWORD`. Não existe senha padrão no código.

Para parar sem apagar os dados:

```bash
docker compose down
```

## Como executar para desenvolvimento

Pré-requisito: JDK 17. O projeto inclui Maven Wrapper; no Linux/macOS, se necessário, rode `chmod +x mvnw` uma vez.

```bash
export LIVRARIA_ADMIN_PASSWORD='defina-uma-senha-local'
./mvnw spring-boot:run
```

O perfil padrão `dev` usa H2 em arquivo (`./data/livraria`), com migrações Flyway. A API fica em <http://localhost:8080>.

No Windows:

```powershell
$env:LIVRARIA_ADMIN_PASSWORD="defina-uma-senha-local"
.\mvnw.cmd spring-boot:run
```

## Endpoints

### Categorias

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/api/categorias` | Público | Lista categorias; aceita `?nome=romance` |
| `GET` | `/api/categorias/{id}` | Público | Consulta uma categoria |
| `POST` | `/api/categorias` | ADMIN | Cadastra uma categoria |
| `PUT` | `/api/categorias/{id}` | ADMIN | Atualiza uma categoria |
| `DELETE` | `/api/categorias/{id}` | ADMIN | Remove categoria sem livros |

### Livros

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/api/livros` | Público | Lista paginada; aceita `categoria`, `termo`, `page`, `size` e `sort` |
| `GET` | `/api/livros/{id}` | Público | Consulta um livro |
| `POST` | `/api/livros` | ADMIN | Cadastra um livro |
| `PUT` | `/api/livros/{id}` | ADMIN | Atualiza um livro |
| `DELETE` | `/api/livros/{id}` | ADMIN | Remove um livro |

Exemplo de cadastro de categoria:

```bash
curl -X POST http://localhost:8080/api/categorias \
  -u admin:SUA_SENHA \
  -H "Content-Type: application/json" \
  -d '{"nome":"Romance","descricao":"Livros de ficção e romance"}'
```

Exemplo de cadastro de livro:

```bash
curl -X POST http://localhost:8080/api/livros \
  -u admin:SUA_SENHA \
  -H "Content-Type: application/json" \
  -d '{
    "titulo":"Dom Casmurro",
    "autor":"Machado de Assis",
    "descricao":"Clássico da literatura brasileira",
    "edicao":"PRIMEIRA",
    "categoriaId":1
  }'
```

## Testes

```bash
./mvnw test
```

A suíte cobre regras de categoria/livro, duplicidade, exclusão com livros, autenticação, validação, fluxo completo categoria → livro e respostas HTTP.

## Estrutura

```text
src/main/java/br/com/fuctura/biblioteca
├── config        # segurança e OpenAPI
├── controllers   # endpoints REST
├── dtos          # requisições, respostas e paginação
├── enums         # edição do livro
├── exceptions    # erros de domínio e tratamento global
├── models        # entidades JPA
├── repositories  # Spring Data JPA
└── services      # regras de negócio

src/main/resources
├── application*.yml
└── db/migration  # schema versionado com Flyway
```

## Limitações atuais

- É uma API de catálogo; ainda não há estoque, venda, empréstimo ou reserva.
- A autenticação é um único administrador configurado por ambiente, adequada para demonstração e uso interno simples.
- Em produção, sirva atrás de HTTPS e mantenha o `.env` fora do Git.

## Autor

Desenvolvido por [Jobson Sena](https://github.com/JobsonSenaPE), profissional em transição para tecnologia, com foco em desenvolvimento Java.
