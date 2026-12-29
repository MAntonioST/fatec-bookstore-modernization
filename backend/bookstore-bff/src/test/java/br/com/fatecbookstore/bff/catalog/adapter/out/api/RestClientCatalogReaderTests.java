package br.com.fatecbookstore.bff.catalog.adapter.out.api;

import br.com.fatecbookstore.bff.catalog.application.CatalogQuery;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RestClientCatalogReaderTests {
    private static final String API_BASE_URL = "http://localhost:8081";
    private MockRestServiceServer server;
    private RestClientCatalogReader reader;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(API_BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        reader = new RestClientCatalogReader(builder.build());
    }

    @AfterEach
    void verifyRequests() {
        server.verify();
    }

    @Test
    void sendsFiltersAndPaginationAndMapsApiResponse() {
        server.expect(requestTo(API_BASE_URL + "/api/v1/catalog?page=1&size=5&search=java&category=programming"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(queryParam("page", "1"))
                .andExpect(queryParam("size", "5"))
                .andExpect(queryParam("search", "java"))
                .andExpect(queryParam("category", "programming"))
                .andRespond(withSuccess("""
                        {
                          "items": [{
                            "id": 41,
                            "title": "Java in Practice",
                            "author": "A. Writer",
                            "publisher": "Fatec Press",
                            "isbn": "9780000000001",
                            "listPrice": 120.00,
                            "salePrice": 99.90,
                            "stockQuantity": 7,
                            "available": true,
                            "categoryNames": ["programming"]
                          }],
                          "page": 1,
                          "pageSize": 5,
                          "totalElements": 11
                        }
                        """, MediaType.APPLICATION_JSON));

        var page = reader.read(new CatalogQuery("java", "programming", 1, 5));

        assertEquals(1, page.page());
        assertEquals(5, page.pageSize());
        assertEquals(11L, page.totalElements());
        assertEquals("Java in Practice", page.items().getFirst().title());
        assertEquals("programming", page.items().getFirst().categoryNames().getFirst());
    }

    @Test
    void omitsBlankOptionalFilters() {
        server.expect(requestTo(API_BASE_URL + "/api/v1/catalog?page=0&size=20"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"items": [], "page": 0, "pageSize": 20, "totalElements": 0}
                        """, MediaType.APPLICATION_JSON));

        var page = reader.read(new CatalogQuery(" ", null, 0, 20));

        assertEquals(0, page.items().size());
        assertEquals(0, page.page());
    }
}
