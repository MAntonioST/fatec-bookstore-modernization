package br.com.fatecbookstore.bff.catalog.config;

import br.com.fatecbookstore.bff.catalog.adapter.out.api.RestClientCatalogReader;
import br.com.fatecbookstore.bff.catalog.application.ListCatalog;
import br.com.fatecbookstore.bff.catalog.application.port.out.CatalogReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class CatalogRestClientConfiguration {

    @Bean
    RestClient catalogApiRestClient(@Value("${bookstore.api.base-url}") String apiBaseUrl) {
        return RestClient.builder().baseUrl(apiBaseUrl).build();
    }

    @Bean
    CatalogReader catalogReader(RestClient catalogApiRestClient) {
        return new RestClientCatalogReader(catalogApiRestClient);
    }

    @Bean
    ListCatalog listCatalog(CatalogReader catalogReader) {
        return new ListCatalog(catalogReader);
    }
}
