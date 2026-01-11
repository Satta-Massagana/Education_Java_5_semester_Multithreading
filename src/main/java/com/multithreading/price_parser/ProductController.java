package com.multithreading.price_parser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/answer")
public class ProductController {

    private final ProductParserService productParserService;

    @Autowired
    public ProductController(ProductParserService productParserService) {
        this.productParserService = productParserService;
    }

    @GetMapping
    public List<ProductEntity> getAllProducts() {
        return productParserService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ProductEntity getProductById(@PathVariable Long id) {
        return productParserService.getProductById(id);
    }

    @GetMapping("/article")
    public ProductEntity getProductByArticle(@RequestParam String article) {
        return productParserService.getProductByArticle(article);
    }

    @PostMapping("/parse")
    public String parseProduct(@RequestParam String query) {
        int saved = productParserService.parseAndSaveProducts(
                List.of(query), 10
        );
        return "Добавлено товаров: " + saved;
    }
}
