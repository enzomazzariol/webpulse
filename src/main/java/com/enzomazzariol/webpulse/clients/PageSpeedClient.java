package com.enzomazzariol.webpulse.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Objects;

@Component
public class PageSpeedClient {

    private final RestClient restClient;
    private final String apiKey;

    public PageSpeedClient(RestClient.Builder builder, @Value("${pagespeed.api-key}") String apiKey){
        this.restClient = builder
                .baseUrl("https://www.googleapis.com/pagespeedonline/v5")
                .build();
        this.apiKey = apiKey;

    }

    public double analyzeWebScore(String targetUrl){
        return Objects.requireNonNull(restClient.get()
                .uri("/runPagespeed?url={url}&strategy={strategy}&key={apiKey}", targetUrl, "mobile", apiKey)
                .retrieve()
                .body(PageSpeedResponse.class)).lighthouseResult().categories().performance().score();
    }
}
