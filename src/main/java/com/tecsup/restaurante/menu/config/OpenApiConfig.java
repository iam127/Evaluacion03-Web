package com.tecsup.restaurante.menu.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl("http://localhost:8080");
        devServer.setDescription("Servidor de Desarrollo");

        Server prodServer = new Server();
        prodServer.setUrl("https://api.restaurante.com");
        prodServer.setDescription("Servidor de Producción");

        Contact contact = new Contact();
        contact.setEmail("tu-email@tecsup.edu.pe");
        contact.setName("Equipo de Desarrollo");
        contact.setUrl("https://www.tecsup.edu.pe");

        License mitLicense = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("API de Gestión de Menú y Platos - Restaurante")
                .version("1.0.0")
                .contact(contact)
                .description("API REST para la gestión integral de menús, platos e insumos en restaurantes. " +
                        "Incluye funcionalidades de CRUD, control de stock, y procesamiento de pedidos.")
                .termsOfService("https://www.tecsup.edu.pe/terminos")
                .license(mitLicense);

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, prodServer));
    }
}