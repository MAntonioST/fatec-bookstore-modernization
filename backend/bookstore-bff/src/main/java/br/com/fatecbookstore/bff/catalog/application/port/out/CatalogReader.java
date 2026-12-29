package br.com.fatecbookstore.bff.catalog.application.port.out;

import br.com.fatecbookstore.bff.catalog.application.CatalogPage;
import br.com.fatecbookstore.bff.catalog.application.CatalogQuery;

/** Output port used by the catalog query use case. */
public interface CatalogReader {
    CatalogPage read(CatalogQuery query);
}
