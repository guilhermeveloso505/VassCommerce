package br.edu.univassouras.vasscommerce;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(
        title = "VassCommerce API",
        version = "1.0",
        description = "API REST de categorias e produtos usada no exercício guiado de front-end."))
@SpringBootApplication
public class VassCommerceApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(VassCommerceApiApplication.class, args);
    }
}
