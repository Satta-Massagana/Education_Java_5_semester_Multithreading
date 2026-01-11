package com.multithreading.price_parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;


public class ProductParser {
    private static final String BASE_URL = "https://poryadok.ru/search/";

    public static String buildSearchUrl(String query, int page) {
        if (page <= 1) {
            return String.format(
                    "%s?q=%s",
                    BASE_URL, query
            );
        } else {
            return String.format(
                    "%s?q=%s&page=%d",
                    BASE_URL, query, page
            );
        }
    }

    public static void testBuilder() {
        String[] testQueries = {
                "тетрадь",
                "горшок",
                "отвертка",
                "салатница"
        };
        for (String query : testQueries) {
            System.out.println("Запрос: \"" + query + "\"");
            System.out.println("Страница 1: " + buildSearchUrl(query, 1));
            System.out.println("Страница 2: " + buildSearchUrl(query, 2));
            System.out.println();
        }
    }

    // метод парсинга, который возвращает список сущностей
    public static List<ProductEntity> parseProductsToEntities(String url) {
        List<ProductEntity> entities = new ArrayList<>();
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(5000)
                    .get();
            Element container = doc.selectFirst("div.products-container");
            if (container == null) {
                return entities;
            }
            Elements products = container.select("div.product.product-tile");
            for (Element product : products) {
                try {
                    String article = product.attr("id");
                    Element nameElement = product.selectFirst("a.product-tile__title span[itemprop=name]");
                    String fullName = nameElement != null ? nameElement.text() : "";
                    String[] nameParts = fullName.split(",", 2);
                    String name = nameParts[0].trim();
                    String description = nameParts.length > 1 ? nameParts[1].trim() : "";
                    Element priceElement = product.selectFirst("div.product-price__price");
                    double price = 0;
                    if (priceElement != null) {
                        String priceText = priceElement.text()
                                .replaceAll("[^\\d,]", "")
                                .replace(",", ".");
                        price = Double.parseDouble(priceText);
                    }
                    ProductEntity entity = new ProductEntity(article, name, description, price);
                    entities.add(entity);
                } catch (Exception e) {
                    System.err.println("Ошибка при создании сущности: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка при парсинге: " + e.getMessage());
        }
        return entities;
    }
}
