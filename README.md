# FatecBookStore — modernização

> Modernização educacional do TCC FatecBookstore-Website, desenvolvido no curso de Análise e Desenvolvimento de Sistemas da FATEC Mogi das Cruzes. Nova base em monólito modular, com backend Java/Spring Boot, frontend Angular e PostgreSQL. O projeto legado permanece como referência de domínio e comportamento, sem ser sobrescrito.

## Objetivo

Reconstruir gradualmente a livraria como uma aplicação web moderna, preservando as funcionalidades e o aprendizado do TCC, mas corrigindo responsabilidades e aumentando testabilidade, segurança e clareza. O legado identificado nesta etapa é formado por duas aplicações Spring MVC/Thymeleaf (loja e portal administrativo), banco MySQL compartilhado, Java 8, Spring Boot 1.4.3, Services/Repositories, DAOs, uma Facade genérica e Strategies.

A modernização começa em um projeto separado. Não há migração de dados nem cópia de segredos do legado nesta etapa.

## Arquitetura proposta

![Diagrama visual da arquitetura proposta](docs/architecture.svg)

O código-fonte do diagrama está em [`docs/architecture.mmd`](docs/architecture.mmd).

- **Angular (SPA):** interface, navegação, estado de tela e validações de experiência. Não é fonte de verdade para regras de negócio.
- **BFF:** contrato HTTP orientado às necessidades da SPA; compõe/adapta respostas e encaminha comandos. Não duplica regras do domínio.
- **API de negócio:** fronteira HTTP enxuta; delega casos de uso aos Services.
- **Application Services:** executam casos de uso, controlam transações quando apropriado e coordenam domínio e Repositories.
- **Domínio:** invariantes e regras de negócio, sem dependência de Angular, HTTP, Spring ou banco.
- **Repositories:** abstração de persistência. Não será criada camada DAO paralela.
- **Banco:** MySQL é a referência inicial por compatibilidade conceitual com o legado; esquema e estratégia de migração ainda serão definidos após mapear os dados e casos de uso.

O diagrama representa a direção das chamadas. As dependências de código devem apontar para regras mais internas; adaptadores externos não devem ser importados pelo domínio.

## Princípios e decisões registradas

1. **Estrutura:** monorepo educacional com aplicações inicialmente separadas (`storefront`, `bff`, `bookstore-api`), permitindo mostrar fronteiras sem dividir o domínio em microserviços.
2. **Responsabilidades:** Controllers tratam HTTP; Services executam casos de uso; domínio protege invariantes; Repositories persistem e consultam.
3. **Sem camadas por tradição:** sem DAO extra e sem Facade obrigatória. Padrões do TCC, como Strategy, permanecem apenas quando representarem uma variação real e testável de política.
4. **SOLID:** aplicar de forma pragmática; abstrações devem responder a uma variação ou fronteira concreta, não existir apenas para aumentar o número de classes.
5. **Java:** Java 25 como alvo inicial; Spring Boot 4.2.0 como baseline pesquisada em 28/12/2026. Confirmar suporte das dependências escolhidas antes de cada inclusão.
6. **Records:** preferidos para DTOs imutáveis e mensagens de entrada/saída quando couberem; entidades JPA não serão Records.
7. **Lombok:** permitido de forma seletiva para reduzir boilerplate; evitar `@Data` em entidades e código de domínio se gerar setters ou igualdade incompatíveis com invariantes.
8. **Comunicação BFF → API:** começar com `RestClient`, síncrono e fluente. A documentação do Spring Framework 7 deprecia `RestTemplate` em favor de `RestClient`; `WebClient` fica reservado a uma necessidade real de I/O reativo, streaming ou alta concorrência não bloqueante.
9. **Contrato HTTP:** JSON versionado (`/api/v1`), DTOs explícitos, validação de entrada, erros consistentes e documentação OpenAPI a introduzir junto ao primeiro endpoint.
10. **Segredos:** credenciais fora do repositório; usar variáveis de ambiente e exemplos com valores fictícios. Nenhuma credencial do arquivo legado é copiada para esta base.

### Tecnologias-base

| Área | Escolha inicial | Motivo / estado |
|---|---|---|
| Backend | Java 25 + Spring Boot 4.2.0 + Maven | Baseline compatível com a faixa oficial de Java publicada pelo Spring Boot; build configurado em módulos Maven. |
| Frontend | Angular 22 + TypeScript 6 + Node.js 22 LTS | Angular 22 aparece como versão ativamente suportada na matriz oficial; compatibilidade deve ser respeitada no ambiente local/CI. |
| Cliente HTTP | Spring `RestClient` | Síncrono para o BFF inicial; substitui a escolha de `RestTemplate` para código novo. |
| Persistência | Repositories Spring Data JPA (quando o modelo for definido) + MySQL | Reaproveita a tecnologia de dados do legado sem preservar DAOs paralelos. Ainda não habilitada no scaffold. |
| Testes | JUnit / Spring Boot Test; testes Angular | Testes unitários para regras, integração para persistência/API e testes de jornada para fluxos de negócio. |
| Observabilidade | Actuator no backend | Health básico no scaffold; métricas e tracing serão avaliados quando houver serviços e ambiente de execução. |

As versões de Angular/Node/TypeScript seguem a matriz oficial consultada em 28/12/2026. Atualizar versões por compatibilidade e suporte, não por perseguir “latest” sem critério.

## Estrutura inicial

```text
.
├── README.md
├── pom.xml                       # agregador Maven
├── services/
│   ├── bookstore-api/            # API e regras/casos de uso
│   └── bookstore-bff/            # BFF HTTP para a SPA
├── frontend/
│   └── storefront/               # SPA Angular
└── docs/
    ├── architecture.mmd
    └── architecture.svg
```

Dentro da API, organizar por funcionalidade/domínio (por exemplo, `catalog`, `cart`, `checkout`) e separar `web`, `application`, `domain` e `infrastructure` conforme a complexidade justificar. Evitar começar com um pacote genérico gigante ou criar microserviços prematuramente.

## O que foi feito neste marco

- Criada uma base nova e separada do TCC original.
- Preparada a estrutura de monorepo para API Java, BFF Java e SPA Angular.
- Registradas neste README a arquitetura, as responsabilidades, as escolhas tecnológicas e o roteiro.
- Adicionado diagrama de arquitetura renderizado e fonte Mermaid.
- Não há endpoints de negócio, regras migradas, banco configurado, dados copiados, Git inicializado ou commit criado neste marco.
- Nenhum arquivo do projeto legado foi alterado.

## Roteiro de evolução

- [x] **Marco 0 — setup:** repositório novo, esqueleto dos três componentes, README e arquitetura documentada.
- [ ] **Marco 1 — baseline executável:** fechar versões/toolchain, configuração local segura, CI de build/teste e health checks.
- [ ] **Marco 2 — descoberta do legado:** mapear fluxos, entidades, regras e dependências; criar testes de caracterização sem copiar credenciais.
- [ ] **Marco 3 — primeiro fluxo vertical (catálogo):** contrato OpenAPI, consulta no backend, cliente no BFF, consumo no Angular e testes ponta a ponta.
- [ ] **Marco 4 — carrinho e checkout:** migrar regras com `BigDecimal`, transações, controle concorrente de estoque e idempotência onde necessário.
- [ ] **Marco 5 — identidade e administração:** autenticação/autorização, segurança CSRF/CORS conforme o desenho de sessão/tokens e separação de permissões.
- [ ] **Marco 6 — migração e operação:** plano de dados, migrações versionadas, observabilidade, implantação e revisão de segurança.

Cada marco deve terminar com critérios verificáveis, testes executados, decisões atualizadas aqui e revisão sua antes de qualquer commit. Commits serão feitos por você; nada será commitado automaticamente.

## Rodar o scaffold

Requisitos previstos: JDK 25, Maven compatível (ou Maven Wrapper a incluir no marco de baseline), Node.js 22.22.3+ e npm compatível com Angular 22.

```bash
# Backend (quando JDK/Maven estiverem instalados)
mvn -pl services/bookstore-api spring-boot:run
mvn -pl services/bookstore-bff spring-boot:run

# Frontend
cd frontend/storefront
npm install
npm start
```

O scaffold ainda não fornece funcionalidade de catálogo nem integração entre BFF e API. O frontend é apenas uma tela inicial demonstrativa. O comando do BFF/API dependerá da configuração de portas, que será fixada no marco executável.

## Segurança e dados do legado

O legado é material educacional e continua sendo tratado como fonte de consulta separada. Antes de qualquer publicação, verificar arquivos de configuração, histórico Git e dados pessoais; não versionar senhas, tokens, chaves ou dumps reais. Para desenvolvimento local, usar variáveis de ambiente e um `.env.example` sem valores secretos.

## Fontes oficiais consultadas

- [Spring Boot — requisitos do sistema](https://docs.spring.io/spring-boot/system-requirements.html)
- [Angular — compatibilidade de versões](https://angular.dev/reference/versions)
- [Spring Framework — REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html)
