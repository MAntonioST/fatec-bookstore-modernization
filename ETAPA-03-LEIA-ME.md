# Etapa 03 — Persistência PostgreSQL do catálogo

Este incremento adiciona o adaptador JDBC que implementa `BookCatalogReader`, o esquema inicial versionado com Flyway e testes do adaptador usando H2 em modo PostgreSQL. O domínio e o caso de uso continuam sem dependência de JDBC ou do driver PostgreSQL.

## O que entra nesta etapa

- `PostgresBookCatalogReader`: filtra livros ativos por termo e categoria, aplica paginação/ordenação estável e carrega categorias sem multiplicar linhas do resultado. Os valores de busca são parâmetros SQL; caracteres-curinga são escapados.
- Migração Flyway para livros, categorias e associação muitos-para-muitos.
- Perfil `postgres`, configurado por variáveis de ambiente.
- Testes do adaptador com H2. Não é necessário ter PostgreSQL instalado para rodá-los.
- Atualização do README e do diagrama para refletir a etapa. O MySQL segue descrito somente como parte do legado.

A migração cria tabelas vazias. Não há carga inventada nem migração de dados do TCC legado, endpoint HTTP, operação de escrita, integração do BFF ou frontend Angular nesta etapa. Os testes H2 não comprovam o comportamento em um servidor PostgreSQL real nem executam a migração Flyway nele.

## Aplicar no clone

Na raiz do repositório:

```bash
git switch main
git pull --ff-only origin main
git switch -c feat/catalog-persistence
unzip -o "$HOME/Downloads/fatecbookstore-catalog-postgres-step-03.zip" -d .
```

O pacote contém um `pom.xml` completo para `bookstore-api`, com as dependências existentes preservadas e JDBC, PostgreSQL, Flyway e H2 (escopo de teste) acrescentados. Ele substitui o `backend/bookstore-api/pom.xml` dessa branch; não substitui o `pom.xml` da raiz.

## Testar antes de commitar

```bash
mvn -pl backend/bookstore-api -am test
```

O comando deve compilar com JDK 25 e executar os testes existentes e os novos testes H2. Rode também `git status --short --branch` para confirmar que só aparecem arquivos previstos da etapa; mantenha `ETAPA-03-LEIA-ME.md` fora do commit.

## PostgreSQL local (opcional nesta validação)

Para iniciar a aplicação apontando para um banco PostgreSQL local já criado, configure credenciais somente na sessão local:

```bash
export BOOKSTORE_DATABASE_URL='jdbc:postgresql://localhost:5432/bookstore'
export BOOKSTORE_DATABASE_USERNAME='bookstore'
export BOOKSTORE_DATABASE_PASSWORD='SUA_SENHA_LOCAL'
export SPRING_PROFILES_ACTIVE=postgres
```

Em seguida, inicie a API com o comando Maven/IDE usado no projeto. O perfil executa a migração Flyway na inicialização. Não versionar senha, arquivo `.env`, string de conexão com credenciais, nem compartilhar prints/logs que revelem segredo. A conexão real é um passo de validação separado; não é pré-requisito para os testes H2.

## Arquivos previstos no PR

- `README.md`
- `docs/architecture.mmd` e `docs/architecture.svg`
- `backend/bookstore-api/pom.xml`
- `backend/bookstore-api/src/main/java/br/com/fatecbookstore/api/catalog/adapter/out/persistence/PostgresBookCatalogReader.java`
- `backend/bookstore-api/src/main/resources/application-postgres.yml`
- `backend/bookstore-api/src/main/resources/db/migration/V1__create_book_catalog.sql`
- `backend/bookstore-api/src/test/java/br/com/fatecbookstore/api/catalog/adapter/out/persistence/PostgresBookCatalogReaderTests.java`
- `backend/bookstore-api/src/test/resources/application.properties`
- `backend/bookstore-api/src/test/resources/catalog-test-schema.sql`

`LICENSE` permanece sem alteração. A documentação atualizada descreve o MySQL apenas no legado e a persistência PostgreSQL desta etapa como implementação ainda sujeita à validação local e ao merge.
