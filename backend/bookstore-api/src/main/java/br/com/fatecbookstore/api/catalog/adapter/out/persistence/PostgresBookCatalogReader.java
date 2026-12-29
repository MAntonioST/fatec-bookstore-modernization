package br.com.fatecbookstore.api.catalog.adapter.out.persistence;

import br.com.fatecbookstore.api.catalog.application.BookCatalogCriteria;
import br.com.fatecbookstore.api.catalog.application.BookCatalogPage;
import br.com.fatecbookstore.api.catalog.application.port.out.BookCatalogReader;
import br.com.fatecbookstore.api.catalog.domain.BookCatalogItem;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Adaptador de saída PostgreSQL para a consulta do catálogo. */
@Repository
public class PostgresBookCatalogReader implements BookCatalogReader {
    private static final String FROM_AND_JOINS = """
            FROM book_catalog_item b
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public PostgresBookCatalogReader(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = Objects.requireNonNull(jdbc, "O acesso JDBC é obrigatório.");
    }

    @Override
    public BookCatalogPage searchActiveBooks(BookCatalogCriteria criteria) {
        Objects.requireNonNull(criteria, "Os critérios de consulta são obrigatórios.");

        QueryFilter filter = buildFilter(criteria);
        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) " + FROM_AND_JOINS + filter.sql(),
                filter.parameters(),
                Long.class
        );
        long totalElements = Objects.requireNonNull(total, "A contagem do catálogo não pode ser nula.");

        MapSqlParameterSource pageParameters = new MapSqlParameterSource()
                .addValues(filter.parameters().getValues())
                .addValue("pageSize", criteria.pageSize())
                .addValue("offset", Math.multiplyExact((long) criteria.page(), criteria.pageSize()));

        String pageSql = """
                SELECT b.id, b.title, b.author, b.publisher, b.isbn,
                       b.list_price, b.sale_price, b.stock_quantity, b.active
                """ + FROM_AND_JOINS + filter.sql() + """
                ORDER BY b.title ASC, b.id ASC
                LIMIT :pageSize OFFSET :offset
                """;

        List<BookRow> books = jdbc.query(pageSql, pageParameters, this::mapBook);
        if (books.isEmpty()) {
            return new BookCatalogPage(List.of(), criteria.page(), criteria.pageSize(), totalElements);
        }

        Map<Long, List<String>> categoriesByBook = loadCategories(books);
        List<BookCatalogItem> items = books.stream()
                .map(book -> new BookCatalogItem(
                        book.id(),
                        book.title(),
                        book.author(),
                        book.publisher(),
                        book.isbn(),
                        book.listPrice(),
                        book.salePrice(),
                        book.stockQuantity(),
                        book.active(),
                        categoriesByBook.getOrDefault(book.id(), List.of())
                ))
                .toList();

        return new BookCatalogPage(items, criteria.page(), criteria.pageSize(), totalElements);
    }

    private QueryFilter buildFilter(BookCatalogCriteria criteria) {
        StringBuilder sql = new StringBuilder(" WHERE b.active = TRUE ");
        MapSqlParameterSource parameters = new MapSqlParameterSource();

        if (criteria.searchTerm() != null) {
            sql.append(" AND (")
                    .append("LOWER(b.title) LIKE :searchTerm ESCAPE '!'")
                    .append(" OR LOWER(b.author) LIKE :searchTerm ESCAPE '!'")
                    .append(" OR LOWER(b.publisher) LIKE :searchTerm ESCAPE '!'")
                    .append(" OR LOWER(b.isbn) LIKE :searchTerm ESCAPE '!'")
                    .append(')');
            String term = escapeLike(criteria.searchTerm().toLowerCase(Locale.ROOT));
            parameters.addValue("searchTerm", "%" + term + "%");
        }

        if (criteria.category() != null) {
            sql.append(" AND EXISTS (")
                    .append("SELECT 1 FROM book_catalog_category bc ")
                    .append("JOIN book_category c ON c.id = bc.category_id ")
                    .append("WHERE bc.book_id = b.id AND LOWER(c.name) = :category")
                    .append(')');
            parameters.addValue("category", criteria.category().toLowerCase(Locale.ROOT));
        }

        return new QueryFilter(sql.toString(), parameters);
    }

    private Map<Long, List<String>> loadCategories(List<BookRow> books) {
        List<Long> ids = books.stream().map(BookRow::id).toList();
        String sql = """
                SELECT bc.book_id, c.name
                FROM book_catalog_category bc
                JOIN book_category c ON c.id = bc.category_id
                WHERE bc.book_id IN (:bookIds)
                ORDER BY c.name ASC
                """;

        Map<Long, List<String>> result = new HashMap<>();
        jdbc.query(sql, new MapSqlParameterSource("bookIds", ids), rs -> {
            long bookId = rs.getLong("book_id");
            result.computeIfAbsent(bookId, ignored -> new ArrayList<>()).add(rs.getString("name"));
        });
        return result;
    }

    private BookRow mapBook(ResultSet rs, int rowNumber) throws SQLException {
        return new BookRow(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("publisher"),
                rs.getString("isbn"),
                rs.getBigDecimal("list_price"),
                rs.getBigDecimal("sale_price"),
                rs.getInt("stock_quantity"),
                rs.getBoolean("active")
        );
    }

    private static String escapeLike(String value) {
        return value.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    private record QueryFilter(String sql, MapSqlParameterSource parameters) { }

    private record BookRow(
            Long id,
            String title,
            String author,
            String publisher,
            String isbn,
            java.math.BigDecimal listPrice,
            java.math.BigDecimal salePrice,
            int stockQuantity,
            boolean active
    ) { }
}
