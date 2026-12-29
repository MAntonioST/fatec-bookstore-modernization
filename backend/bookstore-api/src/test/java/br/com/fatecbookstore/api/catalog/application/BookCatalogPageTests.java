package br.com.fatecbookstore.api.catalog.application;

import br.com.fatecbookstore.api.catalog.domain.BookCatalogItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookCatalogPageTests {

    @Test
    void deveCalcularTotalDePaginasArredondandoParaCima() {
        var page = new BookCatalogPage(List.of(book()), 0, 10, 21);

        assertEquals(3, page.totalPages());
    }

    @Test
    void deveRetornarZeroPaginasQuandoNaoHaResultados() {
        var page = new BookCatalogPage(List.of(), 0, 10, 0);

        assertEquals(0, page.totalPages());
    }

    @Test
    void deveCopiarOConteudoParaManterResultadoImutavel() {
        var source = new ArrayList<>(List.of(book()));
        var page = new BookCatalogPage(source, 0, 10, 1);
        source.clear();

        assertEquals(1, page.items().size());
        assertThrows(UnsupportedOperationException.class, () -> page.items().add(book()));
    }

    @Test
    void naoDeveAceitarMaisItensQueOTamanhoSolicitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new BookCatalogPage(List.of(book(), book()), 0, 1, 2));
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
