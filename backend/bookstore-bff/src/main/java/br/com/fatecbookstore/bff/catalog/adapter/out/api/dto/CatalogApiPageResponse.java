package br.com.fatecbookstore.bff.catalog.adapter.out.api.dto;

import br.com.fatecbookstore.bff.catalog.application.CatalogPage;

import java.util.List;

/** Wire envelope returned by the business API. */
public record CatalogApiPageResponse(
        List<CatalogApiBookResponse> items,
        int page,
        int pageSize,
        long totalElements
) {
    public CatalogApiPageResponse {
        items = List.copyOf(items);
    }

    public CatalogPage toCatalogPage() {
        return new CatalogPage(items.stream().map(CatalogApiBookResponse::toCatalogBook).toList(),
                page, pageSize, totalElements);
    }
}
