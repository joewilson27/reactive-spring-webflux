package com.reactivespring.client;

import com.reactivespring.config.RestClientProperties;
import com.reactivespring.domain.Movie;
import com.reactivespring.domain.MovieInfo;
import com.reactivespring.exception.MoviesInfoClientException;
import com.reactivespring.exception.MoviesInfoServerException;
import com.reactivespring.util.RetryUtil;
import lombok.extern.slf4j.Slf4j;
import lombok.var;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Exceptions;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Component
@Slf4j
public class MoviesInfoRestClient {

    private final WebClient webClient;
    private final RestClientProperties restClientProperties;

    public MoviesInfoRestClient(WebClient webClient, RestClientProperties restClientProperties) {
        this.webClient = webClient;
        this.restClientProperties = restClientProperties;
    }

    public Mono<MovieInfo> retrieveMovieInfo(String movieId) {
        var url = restClientProperties.getMoviesInfoUrl().concat("/{id}");
        return webClient
                .get()
                .uri(url, movieId)
                .retrieve()
                // by default, it will throw exception 500 whether the status from the other service is not throw 500
                // so to handle this, we need to use onStatus
                .onStatus(HttpStatus::is4xxClientError, clientResponse -> {
                    log.info("Status code is :  {}", clientResponse.statusCode().value());
                    if (clientResponse.statusCode().equals(HttpStatus.NOT_FOUND)) {
                        return Mono.error(new MoviesInfoClientException(
                                "There is no MovieInfo Available for the passed in ID : " + movieId,
                                clientResponse.statusCode().value()));
                    }
                    // default error
                    return clientResponse.bodyToMono(String.class)
                            .flatMap(responseMessage -> Mono.error(new MoviesInfoClientException(
                                    responseMessage, clientResponse.statusCode().value()
                            )));
                })
                .onStatus(HttpStatus::is5xxServerError, clientResponse -> {
                    log.info("Status code is :  {}", clientResponse.statusCode().value());
                    return clientResponse.bodyToMono(String.class)
                            .flatMap(responseMessage -> Mono.error(new MoviesInfoServerException(
                                    "Server Exception in MoviesInfoService : " + responseMessage)));
                })
                .bodyToMono(MovieInfo.class)
                //.retry(3) // retry the failed call 3 times before giving up. try testing, and see you'll see 3 times the error 500 for example we are shutdown the service MovieInfo
                // we have another approach to handle this retry, and we can custom when it's retry run
                .retryWhen(RetryUtil.retrySpec()) // it means, the retrying will run 3 times with delay 1 second each time
                .log();
    }

    public Flux<MovieInfo> retrieveMovieInfoStream() {
        var url = restClientProperties.getMoviesInfoUrl().concat("/stream");
        return webClient
                .get()
                .uri(url)
                .retrieve()
                .onStatus(HttpStatus::is4xxClientError, clientResponse -> {
                    log.info("Status code is :  {}", clientResponse.statusCode().value());

                    return clientResponse.bodyToMono(String.class)
                            .flatMap(responseMessage -> Mono.error(new MoviesInfoClientException(
                                    responseMessage, clientResponse.statusCode().value()
                            )));
                })
                .onStatus(HttpStatus::is5xxServerError, clientResponse -> {
                    log.info("Status code is :  {}", clientResponse.statusCode().value());
                    return clientResponse.bodyToMono(String.class)
                            .flatMap(responseMessage -> Mono.error(new MoviesInfoServerException(
                                    "Server Exception in MoviesInfoService : " + responseMessage)));
                })
                .bodyToFlux(MovieInfo.class)
                .retryWhen(RetryUtil.retrySpec())
                .log();
    }
}
