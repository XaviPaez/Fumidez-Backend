package com.fumidez;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(
        scanBasePackages = {
                "com.fumidez",
                "com.distribuida"
        }
)
@EntityScan(basePackages = {
        "com.fumidez",
        "com.distribuida"
})
@EnableJpaRepositories(basePackages = {
        "com.fumidez",
        "com.distribuida"
})
public class FumidezApplication {

    public static void main(String[] args) {
        SpringApplication.run(FumidezApplication.class, args);
    }
}