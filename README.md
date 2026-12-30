# FatecBookStore Modern

Modernização incremental do projeto educacional **FatecBookstore-Website**, desenvolvido no curso de Análise e Desenvolvimento de Sistemas da FATEC Mogi das Cruzes. Este repositório apresenta, sem confundir as etapas, o que existia no trabalho original, o que já foi implementado nesta nova base e o que ainda é objetivo futuro.

> **Estado resumido:** a base Maven tem módulos Java para a API de negócio e o BFF. No catálogo, o modelo de domínio e a aplicação de consulta já existem; ainda não há endpoint REST de catálogo, adaptador de persistência, banco conectado nem frontend Angular integrado.

## Como ler este repositório

- **Legado:** sistema original, mantido como referência histórica e de domínio; não é a arquitetura implementada neste repositório.
- **Implementado:** código que já está presente na modernização, conforme a tabela de estado abaixo.
- **Planejado:** decisões e componentes-alvo que ainda precisam ser construídos e validados. Diagramas não devem ser lidos como prova de implementação.

## Evolução: legado e modernização

| Aspecto | Trabalho original (legado) | Modernização neste repositório |
|---|---|---|
| Aplicações | Loja e portal administrativo em aplicações separadas | Monólito modular Maven, com módulos `bookstore-api` e `bookstore-bff` |
| Interface | Thymeleaf | Angular é a opção planejada; ainda não integrado e sem frontend implementado neste repositório |
| Backend | Java 8, Spring Boot 1.4.3, Spring MVC | Java 25 e Spring Boot 4.2.0 configurados na base atual |
| Dados | MySQL no sistema original | PostgreSQL é o destino escolhido para a modernização; ainda não configurado nem conectado |
| Organização | Controllers/serviços, DAOs genéricos e Facade centralizadora no legado analisado | Separação por domínio e aplicação, casos de uso e portas; sem camada DAO paralela |
| Padrões | Facade e Strategy presentes no material original | Strategy será usada quando houver políticas realmente alternativas; não manter a Facade genérica só por tradição |

O banco MySQL pertence **somente à descrição do sistema legado**. Não há migração de dados do legado nesta etapa, e nenhum segredo ou dado real deve ser copiado para o repositório modernizado.

## Arquitetura

O diagrama separa o legado, o estado de implementação atual e o destino planejado. Linhas contínuas indicam elementos implementados; linhas tracejadas indicam integrações ou componentes ainda planejados.

![Diagrama da evolução da arquitetura: legado, implementação atual e alvo](docs/architecture.svg)

- Fonte editável: [`docs/architecture.mmd`](docs/architecture.mmd).
- **MySQL** aparece exclusivamente na caixa do legado.
- **PostgreSQL**, Angular, endpoint REST de catálogo e adaptadores de persistência aparecem como alvo, não como funcionalidades disponíveis hoje.
- O BFF Java existe como módulo/base de aplicação, mas ainda não está conectado à API.

### Diretrizes arquiteturais

- **Estilo:** monólito modular, não microserviços. Os módulos separados tornam as fronteiras didáticas sem distribuir prematuramente o sistema.
- **API:** controllers devem cuidar do protocolo HTTP e delegar o trabalho aos casos de uso; ainda não há endpoint de negócio do catálogo.
- **Aplicação e domínio:** regras e casos de uso não devem depender de detalhes de HTTP ou banco. A porta de leitura do catálogo está definida; o adaptador ainda falta.
- **Persistência:** PostgreSQL é o destino planejado. Repositories/portas e adaptadores devem evitar uma camada DAO redundante.
- **BFF:** mantido por decisão didática e para adaptar o contrato consumido pela futura SPA, sem duplicar regras de negócio.
- **SOLID e padrões:** aplicar de forma pragmática. Abstrações devem proteger fronteiras ou variações reais, não aumentar classes sem necessidade.
- **Injeção de dependências:** usar composição/DI do Spring; não criar Singleton global.
- **Dados de pagamento:** checkout e pagamento serão simulados, sem provedor real e sem persistir CVC ou dados reais de cartão.

## Estado de implementação

| Marco | Estado | O que existe |
|---|---|---|
| Base do projeto | Implementado | Projeto Maven multi-módulo; módulos `backend/bookstore-api` e `backend/bookstore-bff`; configuração básica e testes de contexto. |
| Catálogo — domínio | Implementado | `BookCatalogItem`, modelo imutável com validações básicas e verificação de disponibilidade. |
| Catálogo — aplicação de consulta | Implementado | `BookCatalogCriteria`, `BookCatalogPage`, caso de uso `ListBookCatalog` e porta de saída `BookCatalogReader`. |
| Catálogo — API HTTP | Pendente | Não há controller/endpoint REST de negócio nem contrato OpenAPI de catálogo. |
| Catálogo — persistência | Pendente | Não há adaptador de banco, migrações Flyway, dependência JPA nem conexão PostgreSQL. |
| Integração BFF → API | Pendente | O BFF ainda não chama a API; `RestClient` é a opção prevista quando essa integração for implementada. |
| Frontend Angular | Pendente | Angular 22 é a direção planejada; frontend ainda não criado/integrado nesta base. |
| Fluxos de compra | Pendente | Carrinho, checkout e pagamento não foram implementados; pagamento futuro será simulado. |

Na validação local reportada para a etapa 2, em **29/12/2026**, `mvn -pl backend/bookstore-api -am test` terminou com **BUILD SUCCESS: 14 testes, 0 falhas, 0 erros e 0 ignorados**. Esse resultado é o da execução informada pelo mantenedor, não uma promessa de que qualquer ambiente terá o mesmo estado sem executar os testes.

## Tecnologias: implementadas e planejadas

| Área | Estado atual | Direção planejada |
|---|---|---|
| Java / build | Java 25; Maven 3.9.9 usado no ambiente de validação | Manter Java 25 e build reproduzível |
| Backend | Spring Boot 4.2.0; módulos API e BFF | API REST e BFF integrados |
| Persistência | Ainda ausente | PostgreSQL, com migrações versionadas e adaptador separado |
| Frontend | Ainda ausente | Angular 22 / TypeScript |
| Testes | Testes de domínio, aplicação e contexto já presentes | Adicionar testes de integração de persistência/API e testes de jornada conforme os fluxos surgirem |
| Observabilidade | Actuator incluído na base Java | Expandir métricas/tracing quando houver necessidade operacional concreta |

As tecnologias planejadas podem mudar por compatibilidade e suporte quando a implementação de cada etapa começar. A presença na coluna de destino não significa que já estejam instaladas ou em execução.

## Estrutura atual relevante

```text
.
├── README.md
├── LICENSE
├── pom.xml
├── backend/
│   ├── bookstore-api/
│   │   └── src/main/java/br/com/fatecbookstore/api/catalog/
│   │       ├── domain/
│   │       └── application/
│   └── bookstore-bff/
└── docs/
    ├── architecture.mmd
    └── architecture.svg
```

A árvore mostra os principais elementos existentes, não uma lista completa de arquivos. A separação de pacotes pode evoluir conforme os adaptadores e endpoints forem adicionados.

## Validar o que está implementado

Com JDK 25 e Maven disponíveis, execute na raiz:

```bash
mvn -pl backend/bookstore-api -am test
```

Esse comando valida os módulos necessários à API e os testes existentes. Ele **não** testa uma integração com PostgreSQL, endpoint REST de catálogo, BFF integrado ou frontend Angular, pois esses componentes ainda não estão implementados.

## Próximos incrementos

1. Implementar e testar a persistência do catálogo em PostgreSQL, com configuração local segura e migrações versionadas.
2. Expor a consulta por API REST, com validação, contrato de resposta e erros consistentes.
3. Integrar o BFF à API e fornecer o contrato que a SPA consumirá.
4. Criar o frontend Angular e validar o fluxo vertical do catálogo.
5. Evoluir para carrinho e checkout simulados, revisando invariantes, estoque, segurança e testes.

Cada incremento deve atualizar este README e o diagrama, declarar o que passou a existir e o que continua pendente, e ser validado antes de merge.

## Segurança e dados

- Não versionar senhas, tokens, chaves, dumps reais ou arquivos `.env`.
- Usar variáveis de ambiente para configurações locais e exemplos com valores fictícios.
- O legado permanece como referência separada; não transportar dados pessoais, credenciais ou recursos sem verificar direitos e necessidade.
- Não guardar CVC nem dados reais de cartão; o pagamento da modernização será demonstrativo/simulado.

## Demonstração

![Vitrine da FatecBookStore com o catálogo de livros](docs/images/storefront.png)

![Vitrine da FatecBookStore com o catálogo de livros](docs/images/books.png)

## Licença

O código original da modernização que os mantenedores têm direito de licenciar é distribuído sob a licença **MIT**, conforme o arquivo [`LICENSE`](LICENSE). Essa concessão **não relicencia automaticamente** o sistema legado, conteúdo didático, marcas, imagens, dependências ou outros materiais de terceiros; cada item mantém seus próprios direitos e termos.
