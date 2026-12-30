# Vitrine do catálogo

Frontend Angular standalone integrado ao endpoint público do BFF: `GET /bff/v1/catalog`.

## Executar localmente

Pré-requisitos: Node.js 22.22.3 ou superior na linha 22, dependências instaladas e os serviços backend em execução:

- API: `http://localhost:8081`
- BFF: `http://localhost:8080`

No terminal, na pasta `frontend/storefront`:

```bash
npm install
npm start
```

Abra `http://localhost:4200`. O servidor de desenvolvimento encaminha `/bff/**` ao BFF local por meio de `proxy.conf.json`; não é necessário configurar CORS para esse fluxo local.

Para validar o build de produção:

```bash
npm run build
```

## Funcionalidades

- Busca por título, autor, editora ou ISBN, com atraso curto para reduzir chamadas durante a digitação.
- Filtro por categoria, quantidade de itens por página e navegação paginada.
- Estados de carregamento, erro com nova tentativa e catálogo vazio.
- Preços em reais e apresentação de estoque/categorias com os campos existentes no contrato do BFF.

O endpoint atual não oferece uma operação para listar categorias. Por isso, as opções de demonstração (`Programação` e `Ficção`) correspondem às categorias dos dados de teste; se o catálogo passar a usar outras categorias, atualize as opções ou evolua o contrato do BFF para fornecê-las.

A vitrine é somente de consulta. Carrinho, detalhes do livro e compra não fazem parte do contrato implementado.
