package br.com.fatecbookstore.bff.catalog.application;

import java.util.List;

/** BFF-facing catalog page and pagination metadata. */
public record CatalogPage(List<CatalogBook> items, int page, int pageSize, long totalElements) {
    public CatalogPage {
        items = List.copyOf(items);
    }
}
