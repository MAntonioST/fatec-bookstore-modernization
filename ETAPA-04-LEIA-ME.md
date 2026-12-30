# Etapa 04 — Endpoint REST do catálogo

Este incremento adiciona o adapter HTTP para a consulta de catálogo existente. O controller recebe filtros/paginação, cria `BookCatalogCriteria`, delega a `ListBookCatalog` e transforma o resultado em DTOs de resposta. A regra do catálogo continua na aplicação/domínio, não no controller.

## Aplicar

Na raiz do repositório:

```bash
git switch main
git pull --ff-only origin main
git switch -c feat/catalog-rest-api
unzip -o "$HOME/Downloads/fatecbookstore-catalog-rest-api-step-04.zip" -d .
```

O pacote é um overlay: não substitui o POM. README, fonte Mermaid e SVG atualizam a documentação para refletir o endpoint incluído nesta etapa. A validação local do incremento ainda é necessária.

## Executar os testes antes do commit

```bash
mvn -pl backend/bookstore-api -am test
```

Se falhar, não faça commit: compartilhe o primeiro erro de compilação ou a primeira causa do teste. Se passar, confira e envie somente os arquivos esperados:

```bash
git status --short --branch
git add README.md docs/architecture.mmd docs/architecture.svg \
  backend/bookstore-api/src/main/java/br/com/fatecbookstore/api/catalog/adapter/in/web/CatalogController.java \
  backend/bookstore-api/src/main/java/br/com/fatecbookstore/api/catalog/adapter/in/web/CatalogApiExceptionHandler.java \
  backend/bookstore-api/src/main/java/br/com/fatecbookstore/api/catalog/adapter/in/web/dto/CatalogBookResponse.java \
  backend/bookstore-api/src/main/java/br/com/fatecbookstore/api/catalog/adapter/in/web/dto/CatalogPageResponse.java \
  backend/bookstore-api/src/test/java/br/com/fatecbookstore/api/catalog/adapter/in/web/CatalogControllerTests.java

git diff --cached --check
git diff --cached --stat
git commit -m "feat: expose catalog search endpoint"
git push -u origin feat/catalog-rest-api
```

`ETAPA-04-LEIA-ME.md` fica fora do commit. Abra um PR da branch `feat/catalog-rest-api` para `main` depois do push. Não altere o `LICENSE`.

## Contrato incluído

`GET /api/v1/catalog` aceita `search` e `category` opcionais, `page` (inicia em zero) e `size` (padrão 20, máximo 100). Retorna envelope com itens e metadados de paginação. Valores inválidos devem resultar em HTTP 400. Ainda não há contrato OpenAPI nem integração do BFF.
