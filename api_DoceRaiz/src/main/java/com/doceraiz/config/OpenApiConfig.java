
package com.doceraiz.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI doceRaizOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Doce Raiz API")
                        .description("API para gerenciamento de produtos, clientes e encomendas da confeitaria Doce Raiz.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipe Doce Raiz")
                        )
                );
    }
}
