package com.example.client;

import com.example.config.DownstreamProperties;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class DownstreamClientConfig {

    @Bean
    public RestClient downstreamRestClient(RestClient.Builder builder, DownstreamProperties props) {
        return createRestClient(builder, props);
    }

    public static RestClient createRestClient(RestClient.Builder builder, DownstreamProperties props) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(props.timeout());
        factory.setReadTimeout(props.timeout());

        return builder
                .baseUrl(props.baseUrl().toString())
                .requestFactory(factory)
                .requestInterceptor((req, body, exec) -> {
                    String id = MDC.get("correlationId");
                    if (id != null && !id.isBlank()) {
                        req.getHeaders().set("X-Correlation-Id", id);
                    }
                    return exec.execute(req, body);
                })
                .build();
    }
}