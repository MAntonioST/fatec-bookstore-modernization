package br.com.fatecbookstore.api.catalog.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookCatalogItemTests {

    @Test
    void deveNormalizarTextosEIdentificarDisponibilidade() {
        var book = new BookCatalogItem(
                1L,
                "  Clean Code  ",
                " Robert C. Martin ",
                "Prentice Hall",
                "978-0132350884",
                new BigDecimal("120.00"),
                new BigDecimal("99.90"),
                3,
                true,
                List.of("  Desenvolvimento  ", "Java")
        );

        assertEquals("Clean Code", book.title());
        assertEquals("Robert C. Martin", book.author());
        assertEquals(List.of("Desenvolvimento", "Java"), book.categoryNames());
        assertTrue(book.isAvailable());
    }

    @Test
    void deveConsiderarIndisponivelLivroInativoOuSemEstoque() {
        var inactiveBook = validBook(false, 10);
        var outOfStockBook = validBook(true, 0);

        assertFalse(inactiveBook.isAvailable());
        assertFalse(outOfStockBook.isAvailable());
    }

    @Test
    void naoDeveAceitarEstoqueNegativo() {
        assertThrows(IllegalArgumentException.class, () -> validBook(true, -1));
    }

    @Test
    void naoDeveAceitarTituloEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> new BookCatalogItem(
                1L,
                " ",
                "Autor",
                "Editora",
                "978-0132350884",
                new BigDecimal("120.00"),
                new BigDecimal("99.90"),
                1,
                true,
                List.of("Java")
        ));
    }

    private BookCatalogItem validBook(boolean active, int stockQuantity) {
        return new BookCatalogItem(
                1L,
                "Clean Code",
                "Robert C. Martin",
                "Prentice Hall",
                "978-0132350884",
                new BigDecimal("120.00"),
                new BigDecimal("99.90"),
                stockQuantity,
                active,
                List.of("Desenvolvimento")
        );
    }
}
