# FatecBookstore Modern — etapa 02: consulta na camada de aplicação

Esta etapa acrescenta o caso de uso de listagem do catálogo, seus critérios/página imutáveis e o port de saída de leitura. Não implementa ainda controller REST, banco, JPA nem BFF; esses adapters entram em incrementos posteriores.

## Aplicar em branch nova

A PR #1 já foi integrada à `main`. Atualize sua cópia local e crie a branch da próxima etapa:

```bash
git switch main
git pull --ff-only origin main
git switch -c feat/catalog-application
```

Na raiz do repositório, confira e extraia este pacote (ajuste o nome se o navegador o salvou com sufixo):

```bash
unzip -t ~/Downloads/feat-catalog-query-application-step-02.zip
unzip -o ~/Downloads/feat-catalog-query-application-step-02.zip -d .
```

Rode os testes da API:

```bash
mvn -pl backend/bookstore-api -am test
```

Os novos testes cobrem normalização dos filtros, limites de paginação, imutabilidade dos resultados, cálculo de páginas e delegação do caso de uso ao port.

## Commit e PR

Depois de `BUILD SUCCESS`:

```bash
git add ETAPA-02-LEIA-ME.md \
  backend/bookstore-api/src/main/java/br/com/fatecbookstore/api/catalog/application \
  backend/bookstore-api/src/test/java/br/com/fatecbookstore/api/catalog/application
git commit -m "feat: add catalog listing use case"
git push -u origin feat/catalog-application
```

No GitHub, abra um Pull Request de `feat/catalog-application` para `main`, revise e faça o merge pelo mesmo fluxo da etapa anterior.

## Estrutura acrescentada

- `application/BookCatalogCriteria.java` — filtros opcionais normalizados e limites de paginação.
- `application/BookCatalogPage.java` — página independente do Spring Data.
- `application/port/out/BookCatalogReader.java` — contrato para o futuro adapter de persistência.
- `application/ListBookCatalog.java` — caso de uso sem dependência de HTTP ou JPA.
