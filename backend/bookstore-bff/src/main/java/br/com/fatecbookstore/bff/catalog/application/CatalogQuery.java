package br.com.fatecbookstore.bff.catalog.application;

/** Input for the BFF catalog query use case. */
public record CatalogQuery(String search, String category, int page, int size) {
}
