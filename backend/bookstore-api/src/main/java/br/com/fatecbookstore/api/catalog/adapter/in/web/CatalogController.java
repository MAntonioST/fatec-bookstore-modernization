package br.com.fatecbookstore.api.catalog.adapter.in.web;

import br.com.fatecbookstore.api.catalog.adapter.in.web.dto.CatalogPageResponse;
import br.com.fatecbookstore.api.catalog.application.BookCatalogCriteria;
import br.com.fatecbookstore.api.catalog.application.ListBookCatalog;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Adapta parâmetros HTTP para a consulta de aplicação do catálogo. */
@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogController {
    private final ListBookCatalog listBookCatalog;

    public CatalogController(ListBookCatalog listBookCatalog) {
        this.listBookCatalog = listBookCatalog;
    }

    @GetMapping
    public CatalogPageResponse search(
            @RequestParam(name = "search", required = false) @Size(max = 120) String searchTerm,
            @RequestParam(name = "category", required = false) @Size(max = 120) String category,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        BookCatalogCriteria criteria = new BookCatalogCriteria(searchTerm, category, page, size);
        return CatalogPageResponse.from(listBookCatalog.execute(criteria));
    }
}
