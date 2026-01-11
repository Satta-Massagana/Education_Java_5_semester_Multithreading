package com.multithreading.price_parser;

import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;


@Service
@Transactional
public class ProductParserService {

    private final ProductRepository productRepository;

    // кастомный пул потоков
    private final ExecutorService executorService =
            Executors.newFixedThreadPool(5);

    @Autowired
    public ProductParserService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public int parseAndSaveProducts(List<String> queries, int maxPages) {

        AtomicInteger savedCounter = new AtomicInteger(0);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (String query : queries) {
            tasks.add(() -> {
                parseQueryPages(query, maxPages, savedCounter);
                return null;
            });
        }
        try {
            executorService.invokeAll(tasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Парсинг прерван", e);
        }
        return savedCounter.get();
    }

    @Transactional
    protected void parseQueryPages(String query,
                                   int maxPages,
                                   AtomicInteger savedCounter) {

        for (int page = 1; page <= maxPages; page++) {

            String url = ProductParser.buildSearchUrl(query, page);
            List<ProductEntity> products =
                    ProductParser.parseProductsToEntities(url);

            if (products.isEmpty()) {
                System.out.println(
                        "Пустая страница → стоп: " + query + ", стр " + page
                );
                break;
            }
            for (ProductEntity entity : products) {
                saveOrUpdate(entity);
                savedCounter.incrementAndGet();
            }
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

    public void initDatabase() {
        List<String> initialQueries = List.of(
                "горшок",
                "тетрадь",
                "отвертка",
                "салатница",
                "кастрюля",
                "сковорода",
                "лампа",
                "стул",
                "ведро",
                "полка"
        );
        System.out.println("Начальная инициализация БД...");
        int saved = parseAndSaveProducts(initialQueries, 10);
        System.out.println("Инициализация завершена. Сохранено: " + saved);
    }

    public void updateDatabaseIfNeeded() {

        LocalDateTime lastParsed = productRepository.findLastParsedAt();
        if (lastParsed != null) {
            Duration duration = Duration.between(lastParsed, LocalDateTime.now());
            if (duration.toHours() < 24) {
                System.out.println("Данные актуальны. Обновление не требуется");
                return;
            }
        }
        System.out.println("Данные устарели, выполняем обновление БД");
        List<String> queries = List.of(
                "горшок",
                "тетрадь",
                "отвертка",
                "салатница",
                "кастрюля",
                "сковорода",
                "лампа",
                "стул",
                "ведро",
                "полка"
        );
        int saved = parseAndSaveProducts(queries, 10);
        System.out.println("Обновление списка товаров завершено. Добавлено/обновлено: " + saved);
    }

    public List<ProductEntity> getAllProducts() {
        return productRepository.findAll();
    }

    public ProductEntity getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public ProductEntity getProductByArticle(String article) {
        return productRepository.findByArticle(article).orElse(null);
    }

    public void printAllProducts() {
        List<ProductEntity> products = productRepository.findAll();
        System.out.println("\n" + "=".repeat(80));
        System.out.println("ТОВАРЫ В БД (" + products.size() + "):");
        System.out.println("=".repeat(80));
        for (ProductEntity p : products) {
            System.out.println(p);
        }
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
    }
}

