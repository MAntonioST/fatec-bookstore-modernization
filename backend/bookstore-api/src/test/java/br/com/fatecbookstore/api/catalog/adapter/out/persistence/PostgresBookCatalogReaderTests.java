package br.com.fatecbookstore.api.catalog.adapter.out.persistence;

import br.com.fatecbookstore.api.catalog.application.BookCatalogCriteria;
import br.com.fatecbookstore.api.catalog.application.BookCatalogPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest(properties = "spring.flyway.enabled=false")
@Import(PostgresBookCatalogReader.class)
@Sql("/catalog-test-schema.sql")
class PostgresBookCatalogReaderTests {
    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PostgresBookCatalogReader reader;

    @BeforeEach
    void setUpCatalog() {
        jdbc.update("DELETE FROM book_catalog_category");
        jdbc.update("DELETE FROM book_category");
        jdbc.update("DELETE FROM book_catalog_item");

        insertBook(1, "Clean Architecture", "Robert Martin", "Java Press", "9780134494166", 120, 99.90, 5, true);
        insertBook(2, "Java Efetivo", "Joshua Bloch", "Novatec", "9788575222485", 80, 75, 0, true);
        insertBook(3, "Node Moderno", "Ana Silva", "Casa do Código", "9786586057891", 65, 60, 2, true);
        insertBook(4, "Java Arquivado", "Autoria Antiga", "Editora Antiga", "9780000000004", 40, 30, 3, false);

        jdbc.update("INSERT INTO book_category (id, name) VALUES (10, 'Arquitetura'), (11, 'Java'), (12, 'Web')");
        jdbc.update("INSERT INTO book_catalog_category (book_id, category_id) VALUES (1, 10), (1, 11), (2, 11), (3, 12), (4, 11)");
    }

    @Test
    void filtersByTermAndCategoryAndReturnsCategories() {
        BookCatalogPage page = reader.searchActiveBooks(new BookCatalogCriteria("JAVA", "Java", 0, 10));

        assertThat(page.totalElements()).isEqualTo(2);
        assertThat(page.items()).extracting(item -> item.title())
                .containsExactly("Clean Architecture", "Java Efetivo");
        assertThat(page.items().getFirst().categoryNames()).containsExactly("Arquitetura", "Java");
        assertThat(page.items().getFirst().listPrice()).isEqualByComparingTo(new BigDecimal("120.00"));
    }

    @Test
    void excludesInactiveBooksAndPagesInStableTitleOrder() {
        BookCatalogPage firstPage = reader.searchActiveBooks(new BookCatalogCriteria(null, null, 0, 2));
        BookCatalogPage secondPage = reader.searchActiveBooks(new BookCatalogCriteria(null, null, 1, 2));

        assertThat(firstPage.totalElements()).isEqualTo(3);
        assertThat(firstPage.items()).extracting(item -> item.title())
                .containsExactly("Clean Architecture", "Java Efetivo");
        assertThat(secondPage.items()).extracting(item -> item.title()).containsExactly("Node Moderno");
        assertThat(firstPage.items()).allSatisfy(item -> assertThat(item.active()).isTrue());
    }

    @Test
    void treatsLikeWildcardsAsLiteralSearchText() {
        BookCatalogPage page = reader.searchActiveBooks(new BookCatalogCriteria("%", null, 0, 10));

        assertThat(page.totalElements()).isZero();
        assertThat(page.items()).isEmpty();
    }

    private void insertBook(
            long id,
            String title,
            String author,
            String publisher,
            String isbn,
            int listPrice,
            double salePrice,
            int stock,
            boolean active
    ) {
        jdbc.update("""
                INSERT INTO book_catalog_item
                    (id, title, author, publisher, isbn, list_price, sale_price, stock_quantity, active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                id, title, author, publisher, isbn, listPrice, salePrice, stock, active
        );
    }
}
