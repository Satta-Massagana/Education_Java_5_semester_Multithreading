package com.multithreading.price_parser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ProductParserScheduler {

    private final ProductParserService productParserService;

    @Autowired
    public ProductParserScheduler(ProductParserService productParserService) {
        this.productParserService = productParserService;
    }

    //@Scheduled(cron = "0 0 0 * * *") //в полночь каждые 24 ч
    @Scheduled(cron = "0 */2 * * * *") // каждые две минуты - для теста
    public void updateProducts() {
        productParserService.updateDatabaseIfNeeded();
    }
}
