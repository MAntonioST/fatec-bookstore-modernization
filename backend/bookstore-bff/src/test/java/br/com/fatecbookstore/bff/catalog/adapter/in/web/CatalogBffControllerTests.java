package br.com.fatecbookstore.bff.catalog.adapter.in.web;

import br.com.fatecbookstore.bff.catalog.application.CatalogBook;
import br.com.fatecbookstore.bff.catalog.application.CatalogPage;
import br.com.fatecbookstore.bff.catalog.application.CatalogQuery;
import br.com.fatecbookstore.bff.catalog.application.ListCatalog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CatalogBffControllerTests {
    private ListCatalog listCatalog;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        listCatalog = mock(ListCatalog.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new CatalogBffController(listCatalog)).build();
    }

    @Test
    void forwardsSearchAndPaginationAndReturnsCatalogPage() throws Exception {
        var expected = new CatalogPage(
                List.of(new CatalogBook(41L, "Java in Practice", "A. Writer", "Fatec Press",
                        "9780000000001", new BigDecimal("120.00"), new BigDecimal("99.90"),
                        7, true, List.of("programming"))),
                1, 5, 11
        );
        when(listCatalog.execute(new CatalogQuery("java", "programming", 1, 5))).thenReturn(expected);

        mockMvc.perform(get("/bff/v1/catalog")
                        .param("search", "java")
                        .param("category", "programming")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(41))
                .andExpect(jsonPath("$.items[0].title").value("Java in Practice"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.pageSize").value(5))
                .andExpect(jsonPath("$.totalElements").value(11));

        verify(listCatalog).execute(new CatalogQuery("java", "programming", 1, 5));
    }

    @Test
    void appliesDefaultPagination() throws Exception {
        var emptyPage = new CatalogPage(List.of(), 0, 20, 0);
        when(listCatalog.execute(new CatalogQuery(null, null, 0, 20))).thenReturn(emptyPage);

        mockMvc.perform(get("/bff/v1/catalog"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.pageSize").value(20));

        verify(listCatalog).execute(new CatalogQuery(null, null, 0, 20));
    }
}
