package com.repomind.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

/**
 * Configures the {@link RestClient} used to communicate with the GitHub REST API.
 */
@Configuration
public class GitHubConfig {

    @Value("${github.api.base-url:https://api.github.com}")
    private String baseUrl;

    @Value("${github.token:}")
    private String token;

    @Bean
    public RestClient githubRestClient(RestClient.Builder builder) {
        RestClient.Builder clientBuilder = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .defaultHeader(HttpHeaders.USER_AGENT, "RepoMind-Backend");

        if (StringUtils.hasText(token)) {
            clientBuilder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        return clientBuilder.build();
    }
}
