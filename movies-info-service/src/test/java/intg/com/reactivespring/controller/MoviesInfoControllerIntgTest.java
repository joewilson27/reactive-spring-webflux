package com.reactivespring.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.google.common.collect.ImmutableList;
import com.reactivespring.domain.MovieInfo;
import com.reactivespring.repository.MovieInfoRepository;
import java.time.LocalDate;
import lombok.var;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.test.StepVerifier;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT) // for this test will use a random port
@ActiveProfiles("test")
@AutoConfigureWebTestClient
class MoviesInfoControllerIntgTest {

    @Autowired
    MovieInfoRepository movieInfoRepository;

    @Autowired
    WebTestClient webTestClient;

    static String MOVIES_INFO_URL = "/v1/movieinfos";

    // let's create some data to test
    @BeforeEach
    void setup() {
        var movieInfos = ImmutableList.of(new MovieInfo(null, "Batman Begins", 2005,
                ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15")),
            new MovieInfo(null, "The Dark Knight", 2008,
                ImmutableList.of("Christian Bale", "HeathLedger"), LocalDate.parse("2008-07-18")),
            new MovieInfo("abc", "Dark Knight Rises", 2012,
                ImmutableList.of("Christian Bale", "Tom Hardy"), LocalDate.parse("2012-07-20")));

        movieInfoRepository.saveAll(movieInfos)
            .blockLast(); // ONLY ALLOWED IN TEST CASES, DON'T DO IN YOUR CONTROLLER

    }

    @AfterEach
    void tearDown() {
        movieInfoRepository.deleteAll().block(); // block() --> same things like blockLast()
    }

    @Test
    void addMovieInfo() {
        //given
        var movieInfo = new MovieInfo(null, "Batman Begins1", 2005,
            ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"));

        //when
        webTestClient.post()
            .uri(MOVIES_INFO_URL)
            .bodyValue(movieInfo)
            .exchange() // exchange() is what is going to make the call to the endpoint
            .expectStatus()
            .isCreated() // status that we expect
            .expectBody(MovieInfo.class) // body that we expect
            .consumeWith(movieInfoEntityExchangeResult -> {
                var savedMovieInfo = movieInfoEntityExchangeResult.getResponseBody();
                assert savedMovieInfo != null;
                assert savedMovieInfo.getMovieInfoId() != null;
            });
    }

    @Test
    void getAllMovieInfos() {
        //when
        webTestClient.get()
            .uri(MOVIES_INFO_URL)
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .expectBodyList(MovieInfo.class)
            .hasSize(3);
    }

    @Test
    void getAllMovieInfos_stream() {
        //given
        var movieInfo = new MovieInfo(null, "Batman Begins1", 2005,
                ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"));

        //when
        webTestClient.post()
                .uri(MOVIES_INFO_URL)
                .bodyValue(movieInfo)
                .exchange() // exchange() is what is going to make the call to the endpoint
                .expectStatus()
                .isCreated() // status that we expect
                .expectBody(MovieInfo.class) // body that we expect
                .consumeWith(movieInfoEntityExchangeResult -> {
                    var savedMovieInfo = movieInfoEntityExchangeResult.getResponseBody();
                    assert savedMovieInfo != null;
                    assert savedMovieInfo.getMovieInfoId() != null;
                });

        //when
        var moviesStreamFlux = webTestClient.get()
                .uri(MOVIES_INFO_URL + "/stream")
                .exchange()
                .expectStatus()
                .is2xxSuccessful()
                .returnResult(MovieInfo.class)
                .getResponseBody();

        StepVerifier.create(moviesStreamFlux)
                .assertNext(movieInfo1 -> {
                   assert movieInfo1.getMovieInfoId() != null;
                })
                .thenCancel() // close connection
                .verify();
    }

    @Test
    void getMovieInfoByYear() {

        var uri = UriComponentsBuilder.fromUriString(MOVIES_INFO_URL)
                        .queryParam("year", 2005)
                        .buildAndExpand().toUri();

        webTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus()
                .is2xxSuccessful()
                .expectBodyList(MovieInfo.class)
                .hasSize(1);
    }

    @Test
    void getMovieInfoById() {
        //given
        var movieInfoId = "abc";
        //when
        webTestClient.get()
            .uri(MOVIES_INFO_URL+"/{id}", movieInfoId)
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .expectBody() // we use another approach for this testing
            .jsonPath("$.name") // name is one of the key in MovieInfo
            .isEqualTo("Dark Knight Rises");
//            .expectBody(MovieInfo.class)
//            .consumeWith(movieInfoEntityExchangeResult -> {
//                var movieInfo = movieInfoEntityExchangeResult.getResponseBody();
//                assertNotNull(movieInfo);
//            });
    }

    @Test
    void getMovieInfoById_notfound() {
        //given
        var movieInfoId = "def";
        //when
        webTestClient.get()
            .uri(MOVIES_INFO_URL+"/{id}", movieInfoId)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void updateMovieInfo() {
        //given
        var movieInfoId = "abc";
        var movieInfo = new MovieInfo(null, "Dark Knight Rises1", 2005,
            ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"));

        //when
        webTestClient.put()
            .uri(MOVIES_INFO_URL+"/{id}", movieInfoId)
            .bodyValue(movieInfo)
            .exchange() // exchange() is what is going to make the call to the endpoint
            .expectStatus()
            .is2xxSuccessful()
            .expectBody(MovieInfo.class) // body that we expect
            .consumeWith(movieInfoEntityExchangeResult -> {
                var updatedMovieInfo = movieInfoEntityExchangeResult.getResponseBody();
                assert updatedMovieInfo != null;
                assert updatedMovieInfo.getMovieInfoId() != null;
                assertEquals("Dark Knight Rises1", updatedMovieInfo.getName());
            });
    }

    @Test
    void updateMovieInfo_notfound() {
        //given
        var movieInfoId = "def"; // try to find an unexpected id
        var movieInfo = new MovieInfo(null, "Dark Knight Rises1", 2005,
            ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"));

        //when
        webTestClient.put()
            .uri(MOVIES_INFO_URL+"/{id}", movieInfoId)
            .bodyValue(movieInfo)
            .exchange() // exchange() is what is going to make the call to the endpoint
            .expectStatus()
            .isNotFound();
    }

    @Test
    void deleteMovieInfo() {
        //given
        var movieInfoId = "abc";

        //when
        webTestClient.delete()
            .uri(MOVIES_INFO_URL+"/{id}", movieInfoId)
            .exchange() // exchange() is what is going to make the call to the endpoint
            .expectStatus()
            .isNoContent();
            // other approach
//            .is2xxSuccessful()
//            .expectBody().isEmpty();
    }
}