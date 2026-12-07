# TechManage — estudo de arquitetura

DEC-013 / TM-10. Este documento descreve a proposta encadeada nos PRs #7–#10, não a versão implantada na branch principal. Projeto de portfólio e laboratório com dados sintéticos.

## Contexto e decisões

O serviço oferece CRUD de registros de usuários, validação de entrada, paginação e persistência relacional. Monólito modular em camadas é suficiente para o domínio atual. Não introduzimos microsserviços, filas ou cache sem necessidade comprovada.

```mermaid
flowchart LR
  C[Cliente API] -->|HTTP Bearer explícito| F[Spring Security]
  F -->|Autoridade de API| W[UserController]
  W -->|Validação e paginação| S[UserService]
  S --> R[UserRepository]
  R --> D[(H2 em memória)]
  W -.-> E[GlobalExceptionHandler]
  O[Operador: hashes de credenciais] --> F
```

### Fronteiras

| Camada | Responsabilidade |
|---|---|
| Segurança | Autenticação por bearer opaco e autorização por rota/método; padrão negar. |
| Controller | Contrato HTTP, validação, paginação limitada e localização do recurso criado. |
| Serviço | Regras CRUD; criação não aceita identidade fornecida pelo cliente. |
| Repository | JPA, consulta paginada e persistência. |
| Banco | Schema explícito, unicidade de e-mail; dados voláteis. |
| Erros | Respostas sanitizadas; sem stacktrace ou detalhe SQL ao cliente. |

O papel cadastral UserType é dado do domínio, não identidade autenticada. Não há sessão, login público, OAuth, permissões por registro ou atribuição individual de auditoria.

```mermaid
sequenceDiagram
  participant C as Cliente
  participant F as Filtro
  participant A as Controller
  participant S as Serviço
  participant R as Repository
  C->>F: POST /api/users + Bearer
  alt Sem credencial válida
    F-->>C: 401
  else Sem permissão de escrita
    F-->>C: 403
  else Editor ou administrador
    F->>A: Requisição autorizada
    A->>S: Dados validados
    S->>R: Persistir com ID gerado
    R-->>S: Registro
    S-->>A: Resultado
    A-->>C: 201 + Location
  end
```

## Contratos e decisões

- [Paginação e erros](pagination-error-contract.md): lista legada preservada; preferir GET /api/users/page, página 0..10000, tamanho 1..100, ordem por ID.
- [ADR-0002 — fronteira de acesso](adr/0002-api-access-boundary.md): leitor, editor e administrador; tokens distintos de 256 bits, servidor recebe hashes. Acesso anônimo anterior é breaking change.
- [Modernização das dependências](dependency-modernization.md): Java 17, Spring Boot 4.0.10, Framework 7.0.11, Security 7.0.9, Hibernate 7.2.25.Final, Tomcat 11.0.27.
- [Auditoria da imagem](security/container-audit.md): ferramenta e bases fixadas por digest, consulta de avisos e critérios de revisão.

## Evidências reproduzíveis anteriores

| Revisão | Evidência | Limite |
|---|---|---|
| [PR #7](https://github.com/Fernandak/techManage/pull/7), a804ad11fe6f81e3a1a00804e3f2beaf864c41d8 | 17 testes; [CI](https://github.com/Fernandak/techManage/actions/runs/47842370732) | H2 e HTTP local |
| [PR #8](https://github.com/Fernandak/techManage/pull/8), 3face39aa331c085ff8abc61c728b2084d331e9e | 23 testes isolados | Paginação/erros |
| [PR #9](https://github.com/Fernandak/techManage/pull/9), 857ddc64578fd6bc62fe119cf599aa9b1ef3be92 | [37 testes](https://github.com/Fernandak/techManage/actions/runs/47915265863); [5 cenários Docker](https://github.com/Fernandak/techManage/actions/runs/47915266611) | Segurança demonstrativa |
| [PR #10](https://github.com/Fernandak/techManage/pull/10), 5f4ea23b300db565bd23c186587d4305cc6a9444 | [37 testes](https://github.com/Fernandak/techManage/actions/runs/47917093803); [Docker 5/5](https://github.com/Fernandak/techManage/actions/runs/47917093866); [OSV](https://github.com/Fernandak/techManage/actions/runs/47917093902) | 122 coordenadas Maven, zero correspondências retornadas naquele dia; não é certificação |

## Evolução condicionada a requisitos reais

Antes de dados pessoais reais: identidade individual e OIDC, TLS, autorização por escopo/tenant, auditoria sem dados sensíveis, limites de requisição e retenção/LGPD. Banco persistente com migrações versionadas, backup e restauração comprovada. Listagem não paginada deve ser descontinuada com contrato explícito. Definir SLO e medir latência/carga antes de otimizar. Revisar dependências, SO/JDK e plugins de build regularmente. Não há benchmark, SLA, alta disponibilidade, implantação produtiva nem evidência de uso real.

## Operação e rollback

Reproduzir comandos do README em ambiente descartável, sem credenciais reais e com acesso local. Validação CI em SHA exato, sem deploy. Imagem executada com UID/GID 10001, rede isolada nos testes, somente leitura e /tmp gravável. Em falha, interromper o contêiner e revogar credenciais se expostas; não reexpor versão anônima ou sem suporte. H2 em memória é perdido no encerramento. A futura persistência exige estratégia de rollback própria. Merge depende de aprovação humana do SHA.
