package br.com.fatecbookstore.bff.catalog.adapter.in.web;

import br.com.fatecbookstore.bff.catalog.application.CatalogPage;
import br.com.fatecbookstore.bff.catalog.application.CatalogQuery;
import br.com.fatecbookstore.bff.catalog.application.ListCatalog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Frontend-facing catalog endpoint; delegates query work to the application layer. */
@RestController
@RequestMapping("/bff/v1/catalog")
public class CatalogBffController {
    private final ListCatalog listCatalog;

    public CatalogBffController(ListCatalog listCatalog) {
        this.listCatalog = listCatalog;
    }

    @GetMapping
    public CatalogPage list(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return listCatalog.execute(new CatalogQuery(search, category, page, size));
    }
}
