package br.com.fatecbookstore.bff.catalog.adapter.out.api;

import br.com.fatecbookstore.bff.catalog.adapter.out.api.dto.CatalogApiPageResponse;
import br.com.fatecbookstore.bff.catalog.application.CatalogPage;
import br.com.fatecbookstore.bff.catalog.application.CatalogQuery;
import br.com.fatecbookstore.bff.catalog.application.port.out.CatalogReader;
import org.springframework.web.client.RestClient;

import java.util.Objects;

/** Synchronous HTTP adapter from the BFF to the business API. */
public class RestClientCatalogReader implements CatalogReader {
    private final RestClient restClient;

    public RestClientCatalogReader(RestClient restClient) {
        this.restClient = Objects.requireNonNull(restClient, "restClient");
    }

    @Override
    public CatalogPage read(CatalogQuery query) {
        Objects.requireNonNull(query, "query");
        CatalogApiPageResponse response = restClient.get()
                .uri(uriBuilder -> {
                    var uri = uriBuilder.path("/api/v1/catalog")
                            .queryParam("page", query.page())
                            .queryParam("size", query.size());
                    if (query.search() != null && !query.search().isBlank()) {
                        uri.queryParam("search", query.search());
                    }
                    if (query.category() != null && !query.category().isBlank()) {
                        uri.queryParam("category", query.category());
                    }
                    return uri.build();
                })
                .retrieve()
                .body(CatalogApiPageResponse.class);

        if (response == null) {
            throw new IllegalStateException("Catalog API returned an empty response body");
        }
        return response.toCatalogPage();
    }
}
