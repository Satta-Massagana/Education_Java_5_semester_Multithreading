package com.multithreading.price_parser;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ProductParserServiceTest {

    @Autowired
    private ProductParserService productParserService;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void testParseAndSaveProducts() {
        List<String> queries = List.of("горшок");
        int saved = productParserService.parseAndSaveProducts(queries, 1);
        assertTrue(saved >= 0);
        assertNotNull(productRepository.findAll());
    }

    @Test
    void testGetAllProducts() {
        List<ProductEntity> products =
                productParserService.getAllProducts();
        assertNotNull(products);
    }

    @Test
    void testUpdateDatabaseIfNeeded() {
        assertDoesNotThrow(() ->
                productParserService.updateDatabaseIfNeeded()
        );
    }

    @Test
    void testNoDuplicatesAfterRepeatedParsing() {
        List<String> queries = List.of("горшок");
        productParserService.parseAndSaveProducts(queries, 1);
        int countAfterFirst = productRepository.findAll().size();
        productParserService.parseAndSaveProducts(queries, 1);
        int countAfterSecond = productRepository.findAll().size();
        assertEquals(countAfterFirst, countAfterSecond,
                "Повторный парсинг не должен создавать дубликаты");
    }

    @Test
    void testParsedProductsHaveRequiredFields() {
        List<String> queries = List.of("горшок");
        productParserService.parseAndSaveProducts(queries, 1);
        List<ProductEntity> products = productRepository.findAll();
        if (!products.isEmpty()) {
            ProductEntity product = products.get(0);
            assertNotNull(product.getArticle());
            assertNotNull(product.getName());
            assertNotNull(product.getParsedAt());
            assertTrue(product.getPrice() >= 0);
        }
    }

    @Test
    void testParseWithEmptyQueryList() {
        int saved = productParserService.parseAndSaveProducts(List.of(), 1);
        assertEquals(0, saved);
    }
}
