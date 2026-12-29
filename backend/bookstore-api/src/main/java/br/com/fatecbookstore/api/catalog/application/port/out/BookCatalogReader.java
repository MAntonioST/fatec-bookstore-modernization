package br.com.fatecbookstore.api.catalog.application.port.out;

import br.com.fatecbookstore.api.catalog.application.BookCatalogCriteria;
import br.com.fatecbookstore.api.catalog.application.BookCatalogPage;

/** Port de saída para ler livros ativos do catálogo. */
@FunctionalInterface
public interface BookCatalogReader {
    BookCatalogPage searchActiveBooks(BookCatalogCriteria criteria);
}
