package br.com.fatecbookstore.api.catalog.adapter.in.web.dto;

import br.com.fatecbookstore.api.catalog.application.BookCatalogPage;

import java.util.List;

/** Envelope paginado e estável para a resposta HTTP do catálogo. */
public record CatalogPageResponse(
        List<CatalogBookResponse> items,
        int page,
        int pageSize,
        long totalElements
) {
    public CatalogPageResponse {
        items = List.copyOf(items);
    }

    public static CatalogPageResponse from(BookCatalogPage page) {
        List<CatalogBookResponse> items = page.items().stream()
                .map(CatalogBookResponse::from)
                .toList();
        return new CatalogPageResponse(items, page.page(), page.pageSize(), page.totalElements());
    }
}
