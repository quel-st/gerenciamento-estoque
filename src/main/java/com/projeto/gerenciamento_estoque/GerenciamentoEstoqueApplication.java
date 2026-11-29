package com.projeto.gerenciamento_estoque;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

// Classe principal responsável por iniciar a aplicação Spring Boot.
@SpringBootApplication(scanBasePackages = "com.projeto")

// Informa onde estão localizadas as entidades do banco de dados.
@EntityScan(basePackages = "com.projeto.model")

// Informa onde estão localizadas as interfaces dos repositórios JPA.
@EnableJpaRepositories(basePackages = "com.projeto.repository")
public class GerenciamentoEstoqueApplication {

    // Método principal que inicia o sistema.
    public static void main(String[] args) {
        SpringApplication.run(GerenciamentoEstoqueApplication.class, args);
    }
}