package br.com.fatecbookstore.bff.catalog.application;

import java.math.BigDecimal;
import java.util.List;

/** BFF-facing catalog item; deliberately independent from the API module. */
public record CatalogBook(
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
    public CatalogBook {
        categoryNames = List.copyOf(categoryNames);
    }
}
