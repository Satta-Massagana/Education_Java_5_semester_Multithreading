package com.multithreading.price_parser;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "article", nullable = false)
    private String article;

    @Column(name = "name", nullable = false, length = 500)
    private String name;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "price", nullable = false)
    private Double price;

    @Column(name = "parsed_at", nullable = false)
    private LocalDateTime parsedAt;

    public ProductEntity() {
        this.parsedAt = LocalDateTime.now();
    }

    public ProductEntity(String article, String name, String description, Double price) {
        this.article = article;
        this.name = name;
        this.description = description;
        this.price = price;
        this.parsedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getArticle() {
        return article;
    }
    public void setArticle(String article) {
        this.article = article;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }
    public void setPrice(Double price) {
        this.price = price;
    }

    public LocalDateTime getParsedAt() {
        return parsedAt;
    }
    public void setParsedAt(LocalDateTime parsedAt) {
        this.parsedAt = parsedAt;
    }

    @Override
    public String toString() {
        return String.format(
                "Product[id=%d, article='%s', name='%s', price=%.2f, parsedAt=%s]",
                id, article, name, price, parsedAt
        );
    }
}
