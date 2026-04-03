package com.ecommerce.flipkartclone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class FlipkartCloneApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlipkartCloneApplication.class, args);
    }

}
