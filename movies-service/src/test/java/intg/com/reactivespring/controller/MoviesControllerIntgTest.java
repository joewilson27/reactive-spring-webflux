package com.reactivespring.controller;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.reactivespring.domain.Movie;
import lombok.var;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Objects;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT) // for this test will use a random port
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@AutoConfigureWireMock(port = 8084) // this port is used by wiremock and the client port is become 8084. Spin up httpserver in port 8084
@TestPropertySource(
        properties = {
            "rest-client.movies-info-url=http://localhost:8084/v1/movieinfos",
            "rest-client.reviews-url=http://localhost:8084/v1/reviews"
        }
)
public class MoviesControllerIntgTest {

    @Autowired
    WebTestClient webTestClient;

    @Test
    void retrieveMovieById() {
        //given
        var movieId = "abc";

        /*
        * in the scope of wiremock, anytime you want to create a response from
        * an http call, that's called a stub
        * */
        stubFor(get(urlEqualTo("/v1/movieinfos/" + movieId)) // because method for /v1/movieinfos/{id} is GET
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("movieinfo.json"))); // format from __files/movieinfo.json

        stubFor(get(urlPathEqualTo("/v1/reviews"))
                //.withQueryParam("movieInfoId", equalTo(movieId))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("reviews.json"))); // format from __files/reviews.json


        //when
        webTestClient.get()
                .uri("/v1/movies/{id}", movieId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Movie.class)
                .consumeWith(movieEntityExchangeResult -> {
                            var movie = movieEntityExchangeResult.getResponseBody();
                            assert Objects.requireNonNull(movie).getReviewList().size() == 2;
                            assertEquals("Batman Begins", movie.getMovieInfo().getName());
                        }
                );
        //then
    }

    @Test
    void retrieveMovieById_404() {
        //given
        var movieId = "abc";

        /*
         * in the scope of wiremock, anytime you want to create a response from
         * an http call, that's called a stub
         * */
        stubFor(get(urlEqualTo("/v1/movieinfos/" + movieId)) // because method for /v1/movieinfos/{id} is GET
                .willReturn(aResponse()
                        .withStatus(404)
                    )); // format from __files/movieinfo.json

//        stubFor(get(urlPathEqualTo("/v1/reviews"))
//                //.withQueryParam("movieInfoId", equalTo(movieId))
//                .willReturn(aResponse()
//                        .withHeader("Content-Type", "application/json")
//                        .withBodyFile("reviews.json"))); // format from __files/reviews.json


        //when
        webTestClient.get()
                .uri("/v1/movies/{id}", movieId)
                .exchange()
                .expectStatus()
                .is4xxClientError()
                .expectBody(String.class)
                .isEqualTo("There is no MovieInfo Available for the passed in ID : abc");

        WireMock.verify(1, getRequestedFor(urlEqualTo("/v1/movieinfos/" + movieId)));
    }

    @Test
    void retrieveMovieById_reviews_404() {
        //given
        var movieId = "abc";

        /*
         * in the scope of wiremock, anytime you want to create a response from
         * an http call, that's called a stub
         * */
        stubFor(get(urlEqualTo("/v1/movieinfos/" + movieId)) // because method for /v1/movieinfos/{id} is GET
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("movieinfo.json"))); // format from __files/movieinfo.json

        // in this case, we found nothing to this services
        stubFor(get(urlPathEqualTo("/v1/reviews"))
                .willReturn(aResponse()
                        .withStatus(404)
                ));


        //when
        webTestClient.get()
                .uri("/v1/movies/{id}", movieId)
                .exchange()
                .expectStatus()
                .isOk() // status from "/v1/movieinfos/"
                .expectBody(Movie.class)
                .consumeWith(movieEntityExchangeResult -> {
                        var movie = movieEntityExchangeResult.getResponseBody();
                        assert Objects.requireNonNull(movie).getReviewList().size() == 0; // reviews is empty
                        assertEquals("Batman Begins", movie.getMovieInfo().getName());
                    }
                );
    }

    @Test
    void retrieveMovieById_5XX() {
        //given
        var movieId = "abc";

        /*
         * in the scope of wiremock, anytime you want to create a response from
         * an http call, that's called a stub
         * */
        stubFor(get(urlEqualTo("/v1/movieinfos/" + movieId)) // because method for /v1/movieinfos/{id} is GET
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("MovieInfo Service is Unavailable")
                )); // format from __files/movieinfo.json

//        stubFor(get(urlPathEqualTo("/v1/reviews"))
//                //.withQueryParam("movieInfoId", equalTo(movieId))
//                .willReturn(aResponse()
//                        .withHeader("Content-Type", "application/json")
//                        .withBodyFile("reviews.json"))); // format from __files/reviews.json


        //when
        webTestClient.get()
                .uri("/v1/movies/{id}", movieId)
                .exchange()
                .expectStatus()
                .is5xxServerError()
                .expectBody(String.class)
                .isEqualTo("Server Exception in MoviesInfoService : MovieInfo Service is Unavailable");

        // then
        WireMock.verify(4, getRequestedFor(urlEqualTo("/v1/movieinfos/" + movieId)));
        // count the endpoint to be called. we are setting retry 3 times to retry + 1 times for running for the first time

//        // this would be error, because we expect 5 times this endpoint to be called
//        WireMock.verify(5, getRequestedFor(urlEqualTo("/v1/movieinfos/" + movieId)));
    }

    @Test
    void retrieveMovieById_Reviews_5XX() {
        //given
        var movieId = "abc";
        stubFor(get(urlEqualTo("/v1/movieinfos/" + movieId))
                .willReturn(aResponse()
                .withHeader("Content-Type", "application/json")
                .withBodyFile("movieinfo.json")));


        stubFor(get(urlPathEqualTo("/v1/reviews"))
                //.withQueryParam("movieInfoId", equalTo(movieId))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Review Service Not Available")
                ));

        //when
        webTestClient.get()
                .uri("/v1/movies/{id}", movieId)
                .exchange()
                .expectStatus()
                .is5xxServerError() // status from "/v1/movieinfos/"
                .expectBody(String.class)
                .isEqualTo("Server Exception in ReviewsService : Review Service Not Available");
        //then
        WireMock.verify(4, getRequestedFor(urlPathMatching("/v1/reviews*"))); // * means whatever the value
        // that might be, we are gonna be matching with regex path
    }

}
