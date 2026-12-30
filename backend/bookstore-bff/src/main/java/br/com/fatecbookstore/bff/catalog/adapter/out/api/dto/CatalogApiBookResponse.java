package br.com.fatecbookstore.bff.catalog.adapter.out.api.dto;

import br.com.fatecbookstore.bff.catalog.application.CatalogBook;

import java.math.BigDecimal;
import java.util.List;

/** Wire representation returned by the business API. */
public record CatalogApiBookResponse(
        Long id,
        String title,
        String author,
        String publisher,
        String isbn,
        BigDecimal listPrice,
        BigDecimal salePrice,
        int stockQuantity,
        boolean available,
        List<String> categoryNames
) {
    public CatalogBook toCatalogBook() {
        return new CatalogBook(id, title, author, publisher, isbn, listPrice, salePrice,
                stockQuantity, available, categoryNames);
    }
}
