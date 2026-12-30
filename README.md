# FatecBookStore Modern

Modernização incremental do projeto educacional **FatecBookstore-Website**, desenvolvido no curso de Análise e Desenvolvimento de Sistemas da FATEC Mogi das Cruzes. Este repositório distingue o trabalho original, o que já foi implementado na modernização e o que continua planejado.

> **Estado resumido:** catálogo, persistência e endpoint HTTP `GET /api/v1/catalog` integrados; os 18 testes da etapa 04 passaram localmente. A etapa 05 inclui o BFF com `RestClient` e `GET /bff/v1/catalog`; validação local do incremento pendente. Angular continua planejado.

## Como ler este repositório

- **Legado:** sistema original, mantido como referência histórica; não é a arquitetura implementada nesta base.
- **Implementado:** código integrado nas etapas anteriores, conforme as tabelas abaixo.
- **Incluído no incremento:** código da etapa em revisão, ainda sujeito à compilação e aos testes locais.
- **Planejado:** componentes ou integrações que ainda não foram construídos.

## Evolução: legado e modernização

| Aspecto | Trabalho original (legado) | Modernização neste repositório |
|---|---|---|
| Aplicações | Loja e portal administrativo em aplicações separadas | Monólito modular Maven, com módulos `bookstore-api` e `bookstore-bff` |
| Interface | Thymeleaf | Angular é a opção planejada; ainda não integrado |
| Backend | Java 8, Spring Boot 1.4.3, Spring MVC | Java 25 e Spring Boot 4.2.0 |
| Dados | MySQL no sistema original | JDBC e Flyway para PostgreSQL implementados; servidor PostgreSQL real ainda não validado |
| Organização | Controllers/serviços, DAOs genéricos e Facade centralizadora | Domínio, aplicação, porta de leitura, adaptador JDBC e adapter HTTP; sem DAO redundante |
| Padrões | Facade e Strategy presentes no material original | Strategy será aplicada onde existirem comportamentos alternativos reais; sem Facade genérica por tradição |

**MySQL pertence somente ao legado.** Não há migração de dados do TCC antigo nem cópia de segredos para a modernização.

## Arquitetura

O diagrama separa o legado, o que já foi validado e o incremento BFF ainda aguardando os testes locais.

![Diagrama da evolução da arquitetura](docs/architecture.svg)

- Fonte editável: [`docs/architecture.mmd`](docs/architecture.mmd).
- O incremento desta etapa acrescenta a chamada síncrona do BFF à API via `RestClient`; validar a suíte local antes do merge.
- PostgreSQL é o destino implementado via JDBC/Flyway; a conexão com instância real ainda não foi validada.

### Contrato HTTP incluído nesta etapa

| Item | Contrato |
|---|---|
| Método e rota | `GET /api/v1/catalog` |
| Filtros | `search` e `category` (opcionais) |
| Paginação | `page` (padrão `0`, mínimo `0`), `size` (padrão `20`, entre `1` e `100`) |
| Resposta | JSON com `items`, `page`, `pageSize` e `totalElements`; cada livro traz campos explícitos, disponibilidade e categorias |
| Erros de entrada | HTTP 400 com `ProblemDetail` para parâmetros inválidos |

A etapa não inclui OpenAPI/Swagger, autenticação, escrita de catálogo nem frontend.

### Contrato BFF incluído nesta etapa

| Item | Contrato |
|---|---|
| Rota pública | `GET /bff/v1/catalog` |
| API chamada | `GET /api/v1/catalog` em `BOOKSTORE_API_BASE_URL` (padrão local `http://localhost:8081`) |
| Filtros e página | Repassa `search`, `category`, `page` e `size` sem regras de negócio duplicadas |
| Falhas upstream | Propaga status 4xx com detalhe seguro; falha de rede/5xx resulta em HTTP 502 |

O cliente de produção é `RestClient`, síncrono e não reativo. Os testes usam `MockRestServiceServer` e MockMvc standalone; não há chamada à API real durante os testes.

### Diretrizes arquiteturais

- **Estilo:** monólito modular; não dividir em microserviços antes de haver necessidade.
- **HTTP:** controller converte parâmetros em critérios e delega ao caso de uso; DTOs separam o contrato externo do domínio.
- **Aplicação e domínio:** não dependem de detalhes HTTP nem JDBC.
- **Persistência:** porta `BookCatalogReader` implementada pelo adaptador JDBC; migração inicial com Flyway.
- **BFF:** mantido por decisão didática, sem duplicar regras de negócio.
- **SOLID e padrões:** usar abstrações para fronteiras ou variações reais, não para aumentar classes sem motivo.
- **Segurança de pagamento:** checkout futuro simulado; não persistir CVC ou dados reais de cartão.

## Estado de implementação

| Marco | Estado | O que existe |
|---|---|---|
| Base do projeto | Implementado | Maven multi-módulo: `bookstore-api` e `bookstore-bff`; configuração básica e testes de contexto. |
| Catálogo — domínio | Implementado | `BookCatalogItem`, modelo imutável com validações e disponibilidade. |
| Catálogo — aplicação | Implementado | Critérios, paginação, `ListBookCatalog` e porta `BookCatalogReader`. |
| Catálogo — persistência | Implementado; teste local reportado | Adaptador `PostgresBookCatalogReader`, migração Flyway, perfil `postgres` e testes H2. Etapa 03 passou localmente com 17 testes; PostgreSQL real ainda não validado. |
| Catálogo — API HTTP | Integrado e validado localmente | Controller, DTOs, `GET /api/v1/catalog` e teste HTTP. Os 18 testes passaram após a correção da configuração explícita do caso de uso. |
| BFF → API | Código incluído na etapa 05; validação pendente | `RestClient` síncrono, porta de aplicação e adaptador de saída; testes de contrato do adaptador e endpoint BFF incluídos. |
| Angular | Pendente | Angular 22 é a direção planejada; aplicação ainda não integrada. |
| Compra | Pendente | Carrinho, checkout e pagamento ainda não implementados; pagamento futuro será simulado. |

A etapa 03 passou localmente com 17 testes; depois da etapa 04, o mantenedor reportou 18 testes aprovados. Isso não equivale a validar uma instância PostgreSQL real. A etapa 05 aguarda execução local da suíte.

## Tecnologias

| Área | Estado atual | Direção |
|---|---|---|
| Java e build | Java 25; Maven 3.9.9 no ambiente local informado | Preservar Java 25 e build reproduzível |
| Backend | Spring Boot 4.2.0 | Evoluir API e integrar BFF |
| Persistência | JDBC, PostgreSQL runtime, Flyway; testes com H2 | Validar migração/conexão em PostgreSQL real |
| Frontend | Ausente | Angular 22 / TypeScript |
| Testes | Domínio, aplicação, persistência H2, contexto e endpoint HTTP | Validar o incremento BFF; PostgreSQL real segue pendente |

## Estrutura relevante

```text
backend/bookstore-api/src/main/java/br/com/fatecbookstore/api/catalog/
├── adapter/
│   ├── in/web/                 # endpoint REST e DTOs
│   └── out/persistence/        # leitor JDBC PostgreSQL
├── application/                # critérios e caso de uso
└── domain/                     # modelo do catálogo
```

## Validar

Com JDK 25 e Maven:

```bash
mvn -pl backend/bookstore-api -am test
```

A etapa 04 passou localmente com 18 testes. Para verificar a integração do BFF, execute também `mvn -pl backend/bookstore-bff -am test`; testes H2 não validam uma instância PostgreSQL real.

## Próximos incrementos

1. Validar localmente a etapa 05 e atualizar o estado após o resultado.
2. Validar migração e consultas em uma instância PostgreSQL real, sem versionar credenciais.
3. Criar o frontend Angular e testar o fluxo vertical do catálogo via BFF.
4. Evoluir para carrinho e checkout simulados, com testes de invariantes e segurança.

Cada avanço atualiza README e diagrama, distinguindo código incluído, validado e ainda planejado.

## Segurança e licença

- Não versionar senhas, tokens, chaves, dumps reais ou `.env`.
- Usar variáveis de ambiente e exemplos com valores fictícios.
- A licença MIT se aplica somente ao código da modernização que os mantenedores têm direito de licenciar. Não relicencia automaticamente o legado, materiais didáticos, marcas, imagens ou dependências de terceiros.
