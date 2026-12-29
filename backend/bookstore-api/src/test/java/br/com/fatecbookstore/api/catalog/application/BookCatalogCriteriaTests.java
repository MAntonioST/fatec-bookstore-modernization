package br.com.fatecbookstore.api.catalog.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookCatalogCriteriaTests {

    @Test
    void deveNormalizarFiltrosOpcionais() {
        var criteria = new BookCatalogCriteria("  Clean Code  ", "   ", 0, 20);

        assertEquals("Clean Code", criteria.searchTerm());
        assertNull(criteria.category());
    }

    @Test
    void deveRejeitarPaginaNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> new BookCatalogCriteria(null, null, -1, 20));
    }

    @Test
    void deveRejeitarTamanhoDePaginaForaDoLimite() {
        assertThrows(IllegalArgumentException.class,
                () -> new BookCatalogCriteria(null, null, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new BookCatalogCriteria(null, null, 0, 101));
    }
}
