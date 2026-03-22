package com.reactivespring.client;

import com.reactivespring.config.RestClientProperties;
import com.reactivespring.domain.Review;
import com.reactivespring.exception.MoviesInfoClientException;
import com.reactivespring.exception.MoviesInfoServerException;
import com.reactivespring.exception.ReviewsClientException;
import com.reactivespring.exception.ReviewsServerException;
import com.reactivespring.util.RetryUtil;
import lombok.extern.slf4j.Slf4j;
import lombok.var;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class ReviewsRestClient {

    private final WebClient webClient;
    private final RestClientProperties restClientProperties;

    public ReviewsRestClient(WebClient webClient, RestClientProperties restClientProperties) {
        this.webClient = webClient;
        this.restClientProperties = restClientProperties;
    }

    public Flux<Review> retrieveReviews(String movieId) {

        var url = UriComponentsBuilder.fromHttpUrl(restClientProperties.getReviewsUrl())
                .queryParam("movieInfoId", movieId)
                .buildAndExpand().toString();

        return webClient.get()
                .uri(url)
                .retrieve()
                .onStatus(HttpStatus::is4xxClientError, clientResponse -> {
                    log.info("Status code is :  {}", clientResponse.statusCode().value());
                    if (clientResponse.statusCode().equals(HttpStatus.NOT_FOUND)) {
                        return Mono.empty();
                    }
                    // default error
                    return clientResponse.bodyToMono(String.class)
                            .flatMap(responseMessage -> Mono.error(new ReviewsClientException(
                                    responseMessage)));
                })
                .onStatus(HttpStatus::is5xxServerError, clientResponse -> {
                    log.info("Status code is :  {}", clientResponse.statusCode().value());
                    return clientResponse.bodyToMono(String.class)
                            .flatMap(responseMessage -> Mono.error(new ReviewsServerException(
                                    "Server Exception in ReviewsService : " + responseMessage)));
                })
                .bodyToFlux(Review.class) // we use bodyToFlux() because we expect a list of reviews (look the return type of this function)
                .retryWhen(RetryUtil.retrySpec());

    }
}
