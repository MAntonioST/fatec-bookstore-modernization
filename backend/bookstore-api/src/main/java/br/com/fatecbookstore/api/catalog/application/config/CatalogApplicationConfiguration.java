package br.com.fatecbookstore.api.catalog.application.config;

import br.com.fatecbookstore.api.catalog.application.ListBookCatalog;
import br.com.fatecbookstore.api.catalog.application.port.out.BookCatalogReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogApplicationConfiguration {

    @Bean
    ListBookCatalog listBookCatalog(BookCatalogReader bookCatalogReader) {
        return new ListBookCatalog(bookCatalogReader);
    }
}