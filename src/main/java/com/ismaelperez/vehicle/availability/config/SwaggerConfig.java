package com.ismaelperez.vehicle.availability.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String API_TITLE = "Vehicle Availability Service";
    private static final String API_VERSION = "v1";
    private static final String API_DESCRIPTION =
            """
            This service tracks which vehicles are available in a specific area of the city.

            Every 90 seconds it calls an external mobility API, maps the response into its own internal model and refreshes the current state in memory.

            The idea is simple: detect when a vehicle appears, detect when one disappears, and expose the latest result through the vehicles API.

            In practice, the service is just answering one question:
            which vehicles are available right now?
            """;
    private static final String AUTHOR_NAME = "Ismael Perez";

    @Bean
    OpenAPI vehicleAvailabilityOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title(API_TITLE)
                        .version(API_VERSION)
                        .description(API_DESCRIPTION)
                        .contact(new Contact().name(AUTHOR_NAME)));
    }
}
