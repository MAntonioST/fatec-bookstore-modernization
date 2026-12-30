package br.com.fatecbookstore.bff.catalog.application;

import br.com.fatecbookstore.bff.catalog.application.port.out.CatalogReader;

import java.util.Objects;

/** Coordinates the catalog read without embedding HTTP or business rules. */
public class ListCatalog {
    private final CatalogReader catalogReader;

    public ListCatalog(CatalogReader catalogReader) {
        this.catalogReader = Objects.requireNonNull(catalogReader, "catalogReader");
    }

    public CatalogPage execute(CatalogQuery query) {
        return catalogReader.read(Objects.requireNonNull(query, "query"));
    }
}
