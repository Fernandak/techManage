# TechManage API – Sistema de Gerenciamento de Usuários

API RESTful desenvolvida com Java + Spring Boot como parte de um desafio técnico. O sistema permite criar, consultar, atualizar e remover usuários, com validações e persistência em banco de dados relacional (H2).

---
## Requisitos

Antes de rodar o projeto, certifique-se de ter as seguintes ferramentas instaladas:

- OpenJDK 17
- Maven 3.9.x ou 3.10.x (imagem de build: 3.10.2)
- Docker *(Se for rodar com container)*
- Git
---
## Tecnologias utilizadas

- Java 17
- Spring Boot 4
- Spring Data JPA
- H2 Database (em memória)
- Bean Validation (Jakarta)
- JUnit 6 + Mockito
- Postman (para testes de API)

---

## Autenticação obrigatória

Defina três tokens aleatórios independentes de 32 bytes (64 caracteres hexadecimais minúsculos) com seu gerenciador de segredos. A aplicação recebe **apenas** os hashes SHA-256 do texto hexadecimal (sem quebra de linha), nas variáveis:

- `TECHMANAGE_READER_SHA256`: consultas.
- `TECHMANAGE_EDITOR_SHA256`: consultas, criação e atualização.
- `TECHMANAGE_ADMIN_SHA256`: todas as operações, inclusive exclusão.

Para cada token gerado com `openssl rand -hex 32`, calcule o hash em uma sessão segura com `printf '%s' "$TOKEN" | sha256sum` e configure somente os 64 caracteres do hash. Não registre tokens em histórico, logs, repositório ou imagens. Os três hashes são obrigatórios e distintos. Clientes enviam `Authorization: Bearer <token>`. O campo cadastral `userType` não concede privilégios. Sem autenticação: 401; sem autorização: 403. Consulte [ADR-0002](docs/adr/0002-api-access-boundary.md).

## Como rodar localmente

**Clone o repositório:**
```bash
git clone https://github.com/Fernandak/techManage.git
cd techManage
```

**Execute o projeto:**
```bash
mvn spring-boot:run
```
## 🐳 Rodar com Docker

###  Build da imagem
```bash
docker build -t techmanage-api .
```
```bash
docker run --rm --read-only --tmpfs /tmp:rw --cap-drop ALL \
  --security-opt no-new-privileges -p 127.0.0.1:8080:8080 \
  -e TECHMANAGE_READER_SHA256 -e TECHMANAGE_EDITOR_SHA256 \
  -e TECHMANAGE_ADMIN_SHA256 techmanage-api
```
---

## Endpoints da API

### ➕ Criar usuário
`POST /api/users`  
Cria um novo usuário

### 📚 Listar todos os usuários
`GET /api/users`  
Retorna todos os usuários cadastrados

### Paginação (preferencial)
`GET /api/users/page?page=0&size=20` — página de 0 a 10000, tamanho de 1 a 100, ordenação por ID.

### 🔍 Buscar por id
`GET /api/users/{id}`  
Retorna um usuário pelo ID. Retorna erro 404 se não encontrado

### ✏️ Atualizar usuário
`PUT /api/users/{id}`  
Atualiza os dados de um usuário existente.

### 🗑️ Deletar usuário
`DELETE /api/users/{id}`  
Exclui um usuário.


## 🔗 Collection do Postman

Collection histórica de referência (configure o Bearer para a revisão atual; conteúdo externo não validado):
[Clique aqui para acessar a collection](https://www.postman.com/blue-crescent-757535/workspace/tech-manage/collection/19646716-6af16ea5-22e9-40a8-aade-ae8b6687bef9?action=share&creator=19646716)


O H2 Console está desativado. O banco padrão é vazio e descartável; o perfil `lab` adiciona somente registros sintéticos e mantém a autenticação obrigatória. Não use esta configuração para dados reais.

---


## Testes

Execute todos os testes com:

```bash
mvn test
```

Inclui:
- Testes unitários do service
- Testes unitários do controller
- Testes de integração do controller

---

## Arquitetura e evidências

- [Estudo arquitetural e diagramas](docs/architecture.md)
- [Modernização e auditoria Maven](docs/dependency-modernization.md)
- [Auditoria de imagens](docs/security/container-audit.md)

Projeto demonstrativo, não destinado a dados pessoais reais. A validação de PRs encadeados não significa publicação na branch principal.
