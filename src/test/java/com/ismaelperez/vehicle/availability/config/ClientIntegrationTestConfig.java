package com.ismaelperez.vehicle.availability.config;

import com.ismaelperez.vehicle.availability.client.VehicleApiClient;
import com.ismaelperez.vehicle.availability.config.properties.ResourcesClientProperties;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

@SpringBootConfiguration
@EnableAutoConfiguration
@EnableConfigurationProperties(ResourcesClientProperties.class)
@Import({WebClientConfig.class, VehicleApiClient.class})
public class ClientIntegrationTestConfig {}
