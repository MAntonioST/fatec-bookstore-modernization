package br.com.fatecbookstore.api.catalog.adapter.in.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/catalog-test-schema.sql")
class CatalogControllerTests {
    @Autowired
    private TestRestTemplate http;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void prepareCatalog() {
        jdbc.update("DELETE FROM book_catalog_category");
        jdbc.update("DELETE FROM book_category");
        jdbc.update("DELETE FROM book_catalog_item");
        jdbc.update("""
                INSERT INTO book_catalog_item
                    (id, title, author, publisher, isbn, list_price, sale_price, stock_quantity, active)
                VALUES
                    (101, 'Effective Java', 'Joshua Bloch', 'Novatec', '9788575222485', 120.00, 99.90, 3, TRUE),
                    (102, 'Java Arquivado', 'Autoria Antiga', 'Editora Antiga', '9780000000002', 80.00, 70.00, 1, FALSE),
                    (103, 'Clean Code', 'Robert Martin', 'Alta Books', '9788576082675', 100.00, 90.00, 0, TRUE)
                """);
        jdbc.update("INSERT INTO book_category (id, name) VALUES (201, 'Java'), (202, 'Arquitetura')");
        jdbc.update("INSERT INTO book_catalog_category (book_id, category_id) VALUES (101, 201), (103, 202)");
    }

    @Test
    void returnsFilteredPagedCatalogAndRejectsInvalidPage() {
        ResponseEntity<String> response = http.getForEntity(
                "/api/v1/catalog?search={search}&category={category}",
                String.class,
                "JAVA",
                "Java"
        );

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody())
                .contains("\"totalElements\":1")
                .contains("\"title\":\"Effective Java\"")
                .contains("\"available\":true")
                .contains("\"categoryNames\":[\"Java\"]")
                .doesNotContain("Java Arquivado");

        ResponseEntity<String> invalidPage = http.getForEntity(
                "/api/v1/catalog?page=-1",
                String.class
        );
        assertThat(invalidPage.getStatusCode().value()).isEqualTo(400);
    }
}
