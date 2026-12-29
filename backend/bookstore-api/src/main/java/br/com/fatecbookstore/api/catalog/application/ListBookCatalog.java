package br.com.fatecbookstore.api.catalog.application;

import br.com.fatecbookstore.api.catalog.application.port.out.BookCatalogReader;

import java.util.Objects;

/** Caso de uso de consulta do catálogo, sem dependência de HTTP ou JPA. */
public final class ListBookCatalog {
    private final BookCatalogReader catalogReader;

    public ListBookCatalog(BookCatalogReader catalogReader) {
        this.catalogReader = Objects.requireNonNull(catalogReader, "O leitor do catálogo é obrigatório.");
    }

    public BookCatalogPage execute(BookCatalogCriteria criteria) {
        Objects.requireNonNull(criteria, "Os critérios de consulta são obrigatórios.");
        return Objects.requireNonNull(
                catalogReader.searchActiveBooks(criteria),
                "O port de leitura não pode retornar uma página nula."
        );
    }
}
