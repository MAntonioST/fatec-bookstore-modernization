package br.com.fatecbookstore.api.catalog.adapter.in.web.dto;

import br.com.fatecbookstore.api.catalog.domain.BookCatalogItem;

import java.math.BigDecimal;
import java.util.List;

/** Representação pública de um item do catálogo; não expõe o modelo interno diretamente. */
public record CatalogBookResponse(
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
    public static CatalogBookResponse from(BookCatalogItem item) {
        return new CatalogBookResponse(
                item.id(),
                item.title(),
                item.author(),
                item.publisher(),
                item.isbn(),
                item.listPrice(),
                item.salePrice(),
                item.stockQuantity(),
                item.isAvailable(),
                item.categoryNames()
        );
    }
}
