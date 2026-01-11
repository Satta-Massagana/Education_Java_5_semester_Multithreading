package com.multithreading.price_parser;

import jakarta.annotation.PreDestroy;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MultiThreadProductParserService {

    private final ProductRepository productRepository;

    private final ExecutorService executorService =
            Executors.newFixedThreadPool(5); // кастомный пул

    public MultiThreadProductParserService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void parseProductsMultiThread(List<String> queries, int maxPages) {

        // потокобезопасный счётчик
        AtomicInteger totalSaved = new AtomicInteger(0);

        // список задач
        List<Callable<Void>> tasks = new ArrayList<>();

        for (String query : queries) {
            tasks.add(() -> {
                parseSingleQuery(query, maxPages, totalSaved);
                return null;
            });
        }

        try {
            executorService.invokeAll(tasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Парсинг был прерван", e);
        }

        System.out.println("ИТОГО сохранено товаров: " + totalSaved.get());
    }

    @Transactional
    protected void parseSingleQuery(String query,
                                    int maxPages,
                                    AtomicInteger totalSaved) {

        for (int page = 1; page <= maxPages; page++) {

            String url = ProductParser.buildSearchUrl(query, page);
            List<ProductEntity> products =
                    ProductParser.parseProductsToEntities(url);

            if (products.isEmpty()) {
                System.out.println(
                        "Пустая страница. Запрос: " + query + ", страница: " + page
                );
                break;
            }

            for (ProductEntity entity : products) {
                saveOrUpdate(entity);
                totalSaved.incrementAndGet();
            }

            System.out.println(
                    "Запрос: " + query +
                            ", страница: " + page +
                            ", товаров: " + products.size()
            );
        }
    }

    private void saveOrUpdate(ProductEntity entity) {

        productRepository.findByArticle(entity.getArticle())
                .ifPresentOrElse(existing -> {
                    existing.setName(entity.getName());
                    existing.setDescription(entity.getDescription());
                    existing.setPrice(entity.getPrice());
                    existing.setParsedAt(LocalDateTime.now());
                }, () -> productRepository.save(entity));
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
    }
}
