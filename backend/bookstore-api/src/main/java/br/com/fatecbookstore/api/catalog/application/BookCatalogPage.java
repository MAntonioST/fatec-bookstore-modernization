package br.com.fatecbookstore.api.catalog.application;

import br.com.fatecbookstore.api.catalog.domain.BookCatalogItem;

import java.util.List;
import java.util.Objects;

/** Resultado imutável e independente de qualquer framework de persistência. */
public record BookCatalogPage(
        List<BookCatalogItem> items,
        int page,
        int pageSize,
        long totalElements
) {
    public BookCatalogPage {
        Objects.requireNonNull(items, "Os livros da página são obrigatórios.");
        items = List.copyOf(items);

        if (page < 0) {
            throw new IllegalArgumentException("A página deve ser maior ou igual a zero.");
        }
        if (pageSize < 1 || pageSize > BookCatalogCriteria.MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "O tamanho da página deve estar entre 1 e "
                            + BookCatalogCriteria.MAX_PAGE_SIZE + "."
            );
        }
        if (totalElements < 0) {
            throw new IllegalArgumentException("O total de livros não pode ser negativo.");
        }
        if (items.size() > pageSize) {
            throw new IllegalArgumentException("A página contém mais livros que o limite solicitado.");
        }
        if (items.size() > totalElements) {
            throw new IllegalArgumentException("O total de livros não pode ser menor que o conteúdo da página.");
        }
    }

    public long totalPages() {
        return totalElements == 0 ? 0 : 1 + (totalElements - 1) / pageSize;
    }
}
