package com.multithreading.price_parser;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
    Optional<ProductEntity> findByArticle(String article);
    @Query("SELECT MAX(p.parsedAt) FROM ProductEntity p")
    LocalDateTime findLastParsedAt();
}