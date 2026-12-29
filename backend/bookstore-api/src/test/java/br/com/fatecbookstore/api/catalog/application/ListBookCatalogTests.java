package br.com.fatecbookstore.api.catalog.application;

import br.com.fatecbookstore.api.catalog.application.port.out.BookCatalogReader;
import br.com.fatecbookstore.api.catalog.domain.BookCatalogItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListBookCatalogTests {

    @Test
    void deveEnviarOsCriteriosAoPortEDevolverAPaginaRecebida() {
        var criteria = new BookCatalogCriteria(" Clean Code ", "Java", 1, 10);
        var expectedPage = new BookCatalogPage(List.of(book()), 1, 10, 11);
        var receivedCriteria = new AtomicReference<BookCatalogCriteria>();
        BookCatalogReader reader = received -> {
            receivedCriteria.set(received);
            return expectedPage;
        };

        var result = new ListBookCatalog(reader).execute(criteria);

        assertSame(criteria, receivedCriteria.get());
        assertSame(expectedPage, result);
        assertEquals(2, result.totalPages());
    }

    @Test
    void deveRejeitarCriteriosNulos() {
        BookCatalogReader reader = criteria -> new BookCatalogPage(List.of(), 0, 10, 0);
        var useCase = new ListBookCatalog(reader);

        assertThrows(NullPointerException.class, () -> useCase.execute(null));
    }

    private BookCatalogItem book() {
        return new BookCatalogItem(
                1L,
                "Clean Code",
                "Robert C. Martin",
                "Prentice Hall",
                "978-0132350884",
                new BigDecimal("120.00"),
                new BigDecimal("99.90"),
                3,
                true,
                List.of("Desenvolvimento")
        );
    }
}
