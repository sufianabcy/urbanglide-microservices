package com.klef.ms.sdp.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

// No bearer token here: DriverService has no login of its own, callers come through UserService
@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("DriverService API")
                        .version("1.0")
                        .description("REST API Documentation")
                        .contact(new Contact()
                                .name("Nischal")
                                .email("singananischal@gmail.com")));
    }
}
