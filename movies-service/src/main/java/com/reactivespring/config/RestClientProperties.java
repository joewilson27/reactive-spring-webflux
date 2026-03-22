package com.reactivespring.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rest-client")
public class RestClientProperties {

    private String moviesInfoUrl;
    private String reviewsUrl;

    public String getMoviesInfoUrl() {
        return moviesInfoUrl;
    }

    public void setMoviesInfoUrl(String moviesInfoUrl) {
        this.moviesInfoUrl = moviesInfoUrl;
    }

    public String getReviewsUrl() {
        return reviewsUrl;
    }

    public void setReviewsUrl(String reviewsUrl) {
        this.reviewsUrl = reviewsUrl;
    }
}
