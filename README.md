# Livraria API

API REST para cadastro e consulta de categorias e livros de uma livraria, desenvolvida em Java com Spring Boot e Spring Data JPA.

> Projeto de estudos e portfólio, criado para praticar desenvolvimento backend, modelagem de entidades, DTOs, validação e persistência relacional.

## Funcionalidades atuais

- Cadastro, consulta, atualização e exclusão de categorias.
- Busca de categoria pelo nome.
- Consulta de livro pelo identificador.
- Listagem de livros por categoria.
- Exclusão de livro.
- Validação dos dados de categoria:
  - nome obrigatório, entre 3 e 15 caracteres;
  - descrição obrigatória, entre 10 e 50 caracteres;
  - nome de categoria único.
- Separação entre entidades, DTOs, controllers, services e repositories.

## Tecnologias

- Java 17
- Spring Boot 4.0.6
- Spring Web MVC
- Spring Data JPA
- H2 Database
- PostgreSQL (driver incluído para evolução do projeto)
- Maven
- Lombok

## Modelo de dados

O projeto trabalha com duas entidades principais:

- `Categoria`: identificador, nome, descrição e lista de livros associados.
- `Livro`: identificador, título, autor, texto, descrição, edição e categoria.

A edição do livro é representada pelo enum `Edicao`, com os valores `PRIMEIRA`, `SEGUNDA` e `TERCEIRA`.

## Estrutura do projeto

```text
src/main/java/br/com/fuctura/biblioteca
├── controllers   # endpoints REST de categorias e livros
├── dtos          # objetos de transferência de dados
├── enuns         # enum de edição
├── models        # entidades JPA
├── repositories  # acesso a dados com Spring Data JPA
└── services      # regras de negócio
```

## Como executar

### Pré-requisitos

- JDK 17

O projeto inclui o Maven Wrapper, portanto não é necessário instalar o Maven separadamente.

### Linux ou macOS

```bash
git clone https://github.com/JobsonSenaPE/livraria.git
cd livraria
./mvnw spring-boot:run
```

### Windows

```powershell
git clone https://github.com/JobsonSenaPE/livraria.git
cd livraria
.\mvnw.cmd spring-boot:run
```

Por padrão, a aplicação fica disponível em:

```text
http://localhost:8080
```

## Endpoints

### Categorias

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/categoria` | Lista as categorias |
| `GET` | `/categoria/{id}` | Consulta uma categoria pelo ID |
| `GET` | `/categoria/nome/{nome}` | Busca uma categoria pelo nome |
| `POST` | `/categoria` | Cadastra uma categoria |
| `PUT` | `/categoria/{id}` | Atualiza uma categoria |
| `DELETE` | `/categoria/{id}` | Remove uma categoria |

Exemplo de cadastro de categoria:

```bash
curl -X POST http://localhost:8080/categoria \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Romance",
    "descricao": "Livros de ficção e romance"
  }'
```

### Livros

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/livro/{id}` | Consulta um livro pelo ID |
| `GET` | `/livro?categoria={id}` | Lista livros de uma categoria |
| `DELETE` | `/livro/{id}` | Remove um livro |

Exemplo de consulta por categoria:

```bash
curl "http://localhost:8080/livro?categoria=1"
```

## Testes

O projeto possui o teste de inicialização do contexto do Spring Boot. Para executá-lo:

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

## Status e próximos passos

Este é um projeto em desenvolvimento. As próximas evoluções planejadas são:

- completar o CRUD de livros com cadastro e atualização via API;
- implementar a camada de serviço de livros;
- configurar PostgreSQL com Docker Compose;
- adicionar testes de controller, service e repository com JUnit e Mockito;
- documentar a API com Swagger/OpenAPI;
- adicionar tratamento global de erros;
- incluir integração contínua com GitHub Actions.

## Autor

Desenvolvido por [Jobson Sena](https://github.com/JobsonSenaPE), profissional em transição para a área de tecnologia, com foco em desenvolvimento Java.
