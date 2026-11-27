package com.udea.vuelos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class VuelosApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(VuelosApiApplication.class, args);
    }
}
