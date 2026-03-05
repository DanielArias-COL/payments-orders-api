package com.neodev.payments_orders.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Hola Mundo: Configuración del cliente HTTP RestTemplate.
 *
 * Responsabilidad: Configurar RestTemplate con timeouts para integraciones externas.
 * Relación: Usado por ExternalNotificationService para llamadas HTTP.
 * Por qué existe: Centraliza la configuración del cliente HTTP con timeouts apropiados.
 */
@Configuration
public class RestTemplateConfig {

    @Value("${external.api.connect-timeout:5000}")
    private int connectTimeout;

    @Value("${external.api.read-timeout:10000}")
    private int readTimeout;

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        return new RestTemplate(factory);
    }
}

