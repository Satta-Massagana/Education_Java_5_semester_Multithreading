package com.multithreading.price_parser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class PriceParserApplication implements CommandLineRunner {

    @Autowired
    private ProductParserService productParserService;

	public static void main(String[] args) {
        SpringApplication.run(PriceParserApplication.class, args);
        System.out.println("ok");
    }

    @Override
    public void run(String... args) {
        productParserService.initDatabase();
        productParserService.printAllProducts();
    }

}
