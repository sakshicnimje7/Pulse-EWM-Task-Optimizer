package com.pulse.ewm.config;

import com.sap.cloud.sdk.cloudplatform.connectivity.DefaultDestinationLoader;
import com.sap.cloud.sdk.cloudplatform.connectivity.DestinationAccessor;
import com.sap.cloud.sdk.cloudplatform.connectivity.DestinationLoader;
import com.sap.cloud.sdk.cloudplatform.connectivity.HttpDestination;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "sap.ewm.enabled", havingValue = "true")
public class SapCloudSdkConfig {

    @Value("${sap.ewm.destination-name}")
    private String destinationName;

    @Value("${sap.ewm.service-path}")
    private String servicePath;

    @Value("${sap.ewm.service-name}")
    private String serviceName;

    @Bean
    public DestinationLoader destinationLoader() {
        return new DefaultDestinationLoader();
    }

    @Bean
    public HttpDestination ewmHttpDestination(DestinationLoader destinationLoader) {
        DestinationAccessor.prependDestinationLoader(destinationLoader);
        return DestinationAccessor.getDestination(destinationName).asHttp();
    }

    @Bean
    public SapEwmODataClient sapEwmODataClient(HttpDestination ewmHttpDestination) {
        return new SapEwmODataClient(ewmHttpDestination, servicePath, serviceName);
    }

    public record SapEwmODataClient(HttpDestination destination, String servicePath, String serviceName) {
    }
}
