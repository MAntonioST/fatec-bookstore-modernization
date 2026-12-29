package br.com.fatecbookstore.api.catalog.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Imagem imutável dos dados necessários para exibir um livro no catálogo.
 * Não é uma entidade JPA nem representa campos administrativos, upload ou carrinho.
 */
public record BookCatalogItem(
        Long id,
        String title,
        String author,
        String publisher,
        String isbn,
        BigDecimal listPrice,
        BigDecimal salePrice,
        int stockQuantity,
        boolean active,
        List<String> categoryNames
) {
    public BookCatalogItem {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("O id do livro deve ser positivo.");
        }

        title = requiredText(title, "título");
        author = requiredText(author, "autor");
        publisher = requiredText(publisher, "editora");
        isbn = requiredText(isbn, "ISBN");

        listPrice = nonNegative(listPrice, "preço de lista");
        salePrice = nonNegative(salePrice, "preço de venda");

        if (stockQuantity < 0) {
            throw new IllegalArgumentException("O estoque não pode ser negativo.");
        }

        Objects.requireNonNull(categoryNames, "As categorias são obrigatórias.");
        categoryNames = categoryNames.stream()
                .map(category -> requiredText(category, "categoria"))
                .toList();
    }

    public boolean isAvailable() {
        return active && stockQuantity > 0;
    }

    private static String requiredText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("O campo " + field + " é obrigatório.");
        }
        return value.strip();
    }

    private static BigDecimal nonNegative(BigDecimal value, String field) {
        Objects.requireNonNull(value, "O campo " + field + " é obrigatório.");
        if (value.signum() < 0) {
            throw new IllegalArgumentException("O campo " + field + " não pode ser negativo.");
        }
        return value;
    }
}
