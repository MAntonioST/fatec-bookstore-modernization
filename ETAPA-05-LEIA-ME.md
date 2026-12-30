# Etapa 05 — BFF para o catálogo

Este incremento liga o BFF à API de negócio usando **Spring `RestClient`** (síncrono), expõe `GET /bff/v1/catalog` para a futura SPA e mantém os DTOs do BFF independentes do módulo da API. Não usa `RestTemplate`.

## Revisão de compatibilidade

- O `bookstore-bff/pom.xml` atual já declara `spring-boot-starter-webmvc` e `spring-boot-starter-test`; não é necessário adicionar dependência.
- O Spring Framework usado pelo Spring Boot 4.2.0 fornece `org.springframework.web.client.RestClient`.
- O `application.yml` do BFF já define `bookstore.api.base-url` como `${BOOKSTORE_API_BASE_URL:http://localhost:8081}`; não precisa ser substituído.
- A API define por padrão a porta `8081` e o BFF a porta `8080`.
- A API responde em `GET /api/v1/catalog` com `items`, `page`, `pageSize`, `totalElements` e itens com os mesmos campos mapeados pelo adaptador.

## Aplicar

Na raiz do repositório atualizado:

```bash
git switch main
git pull --ff-only origin main
git switch -c feat/catalog-bff-integration
unzip -o "$HOME/Downloads/fatecbookstore-catalog-bff-step-05.zip" -d .
```

O pacote é um overlay: não substitui o POM nem o `application.yml`. README, Mermaid e SVG refletem o código incluído na etapa; o BFF ainda deve ser validado localmente.

## Validar antes de commitar

```bash
mvn -pl backend/bookstore-bff -am test
```

A suíte inclui o teste de contexto existente do BFF, testes do controller com MockMvc standalone e testes do adaptador HTTP com `MockRestServiceServer`. Se falhar, não faça commit: envie a primeira causa do erro para corrigirmos antes do PR.

Se passar:

```bash
git status --short --branch
git add README.md docs/architecture.mmd docs/architecture.svg \
  backend/bookstore-bff/src/main/java/br/com/fatecbookstore/bff/catalog \
  backend/bookstore-bff/src/test/java/br/com/fatecbookstore/bff/catalog

git diff --cached --check
git diff --cached --stat
git commit -m "feat: integrate catalog BFF with business API"
git push -u origin feat/catalog-bff-integration
```

`ETAPA-05-LEIA-ME.md` fica fora do commit. Abra um PR da branch `feat/catalog-bff-integration` para `main` depois do push.

## Contratos

- BFF para Angular: `GET http://localhost:8080/bff/v1/catalog`
- BFF para API: `GET http://localhost:8081/api/v1/catalog`
- Parâmetros: `search`, `category` opcionais; `page` padrão `0`; `size` padrão `20`.
- O BFF repassa filtros e paginação e publica um envelope próprio com campos compatíveis com a API, sem importar classes do módulo `bookstore-api`.
- Respostas 4xx da API são devolvidas com status e detalhe seguro; falhas de conexão e respostas 5xx são convertidas em HTTP 502 sem expor dados internos.

A configuração pode ser sobrescrita por `BOOKSTORE_API_BASE_URL` e as portas por `BOOKSTORE_BFF_PORT` / `BOOKSTORE_API_PORT`. Sem API disponível, o endpoint BFF responde 502; iniciar o contexto do BFF não exige que a API esteja executando.
