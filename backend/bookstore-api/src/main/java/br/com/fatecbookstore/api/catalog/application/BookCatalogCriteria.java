package br.com.fatecbookstore.api.catalog.application;

/**
 * Critérios normalizados para consulta do catálogo.
 * A camada HTTP poderá mapear parâmetros da API para este tipo.
 */
public record BookCatalogCriteria(
        String searchTerm,
        String category,
        int page,
        int pageSize
) {
    public static final int MAX_PAGE_SIZE = 100;

    public BookCatalogCriteria {
        searchTerm = normalizeOptionalText(searchTerm);
        category = normalizeOptionalText(category);

        if (page < 0) {
            throw new IllegalArgumentException("A página deve ser maior ou igual a zero.");
        }
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "O tamanho da página deve estar entre 1 e " + MAX_PAGE_SIZE + "."
            );
        }
    }

    private static String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.strip();
        return normalized.isEmpty() ? null : normalized;
    }
}
