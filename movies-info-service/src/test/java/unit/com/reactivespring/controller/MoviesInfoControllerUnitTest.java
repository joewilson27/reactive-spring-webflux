package com.reactivespring.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import com.reactivespring.domain.MovieInfo;
import com.reactivespring.service.MoviesInfoService;
import java.time.LocalDate;
import lombok.var;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@WebFluxTest(controllers = MoviesInfoController.class)
@AutoConfigureWebTestClient
public class MoviesInfoControllerUnitTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean // this annotation is injecting a spring bean into the spring context
    private MoviesInfoService moviesInfoServiceMock;

    static String MOVIES_INFO_URL = "/v1/movieinfos";

    @Test
    void getAllMoviesInfo() {

        var movieInfos = ImmutableList.of(new MovieInfo(null, "Batman Begins", 2005,
                ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15")),
            new MovieInfo(null, "The Dark Knight", 2008,
                ImmutableList.of("Christian Bale", "HeathLedger"), LocalDate.parse("2008-07-18")),
            new MovieInfo("abc", "Dark Knight Rises", 2012,
                ImmutableList.of("Christian Bale", "Tom Hardy"), LocalDate.parse("2012-07-20")));

        // Mock is injecting the service, then remember the method getAllMovieInfos from the service is return a Flux reactive
        when(moviesInfoServiceMock.getAllMovieInfos()).thenReturn(Flux.fromIterable(movieInfos));

        webTestClient.get()
            .uri(MOVIES_INFO_URL)
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .expectBodyList(MovieInfo.class)
            .hasSize(3);

        // the benefit of this unit test, you don't need to embedded Mongo anymore which we used on repository,
        // because we added the data inline onto this Unit Test
    }

    @Test
    void getMovieInfoById() {
        //given
        var movieInfoId = "abc";
        var movieInfo = new MovieInfo("abc", "Dark Knight Rises", 2012,
            ImmutableList.of("Christian Bale", "Tom Hardy"), LocalDate.parse("2012-07-20"));

        when(moviesInfoServiceMock.getMovieInfoById(isA(String.class))).thenReturn(Mono.just(movieInfo));

        //when
        webTestClient.get()
            .uri(MOVIES_INFO_URL+"/{id}", movieInfoId)
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
//            .expectBody() // we use another approach for this testing
//            .jsonPath("$.name") // name is one of the key in MovieInfo
//            .isEqualTo("Dark Knight Rises");
            .expectBody(MovieInfo.class)
            .consumeWith(movieInfoEntityExchangeResult -> {
                var movieInfoById = movieInfoEntityExchangeResult.getResponseBody();
                assertNotNull(movieInfoById);
                assertEquals("Dark Knight Rises", movieInfoById.getName());
            });
    }

    @Test
    void addMovieInfo() {
        //given
        var movieInfo = new MovieInfo(null, "Batman Begins1", 2005,
            ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"));

        when(moviesInfoServiceMock.addMovieInfo(isA(MovieInfo.class))).thenReturn(
            // make sure the return type of addMovieInfo method
            Mono.just(
                // then we just add the same data that we want to add like above
                new MovieInfo("mockId", "Batman Begins1", 2005,
                    ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"))
                // look at here, we hard-coded the id, so the data will have this id
            )
        );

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
                // check our custom id
                assertEquals("mockId", savedMovieInfo.getMovieInfoId());
            });
    }

    @Test
    void updateMovieInfo() {
        //given
        var movieInfoId = "abc";
        // the data that we want to update
        var movieInfo = new MovieInfo(null, "Dark Knight Rises1", 2005,
            ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"));

        when(moviesInfoServiceMock.updateMovieInfo(isA(MovieInfo.class), isA(String.class))).thenReturn(
            Mono.just(
                // make sure you return the same data as you want to update
                new MovieInfo(movieInfoId, "Dark Knight Rises2", 2005,
                    ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"))
            )
        );

        //when
        webTestClient.put()
            .uri(MOVIES_INFO_URL+"/{id}", movieInfoId)
            .bodyValue(movieInfo)
            .exchange() // exchange() is what is going to make the call to the endpoint
            .expectStatus()
            .is2xxSuccessful() // status that we expect
            .expectBody(MovieInfo.class) // body that we expect
            .consumeWith(movieInfoEntityExchangeResult -> {
                var updatedMovieInfo = movieInfoEntityExchangeResult.getResponseBody();
                assert updatedMovieInfo != null;
                assert updatedMovieInfo.getMovieInfoId() != null;
                assertEquals("Dark Knight Rises2", updatedMovieInfo.getName());
                assertEquals("abc", updatedMovieInfo.getMovieInfoId());
            });
    }

    @Test
    void updateMovieInfo_notfound() {
        //given
        var movieInfoId = "def";
        // the data that we want to update
        var movieInfo = new MovieInfo(null, "Dark Knight Rises1", 2005,
                ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"));

        when(moviesInfoServiceMock.updateMovieInfo(isA(MovieInfo.class), isA(String.class)))
                .thenReturn(Mono.empty());

        //when
        webTestClient.put()
                .uri(MOVIES_INFO_URL+"/{id}", movieInfoId)
                .bodyValue(movieInfo)
                .exchange() // exchange() is what is going to make the call to the endpoint
                .expectStatus()
                .isNotFound();
                //.is2xxSuccessful();
    }

    @Test
    void deleteMovieInfo() {
        //given
        var movieInfoId = "abc";

        when(moviesInfoServiceMock.deleteMovieInfo(isA(String.class))).thenReturn(
            Mono.empty()
        );

        //when
        webTestClient.delete()
            .uri(MOVIES_INFO_URL+"/{id}", movieInfoId)
            .exchange() // exchange() is what is going to make the call to the endpoint
            .expectStatus()
            .isNoContent();
    }

    @Test
    void addMovieInfo_validation() {
        //given
        var movieInfo = new MovieInfo(null, "", -2005,
            ImmutableList.of(""), LocalDate.parse("2005-06-15"));

        when(moviesInfoServiceMock.addMovieInfo(isA(MovieInfo.class))).thenReturn(
            Mono.just(
                new MovieInfo("mockId", "Batman Begins1", 2005,
                    ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"))
            )
        );

        //when
        webTestClient.post()
            .uri(MOVIES_INFO_URL)
            .bodyValue(movieInfo)
            .exchange() // exchange() is what is going to make the call to the endpoint
            .expectStatus()
            .isBadRequest() // status that we expect
        .expectBody(String.class)
            .consumeWith(stringEntityExchangeResult -> {
                var responseBody = stringEntityExchangeResult.getResponseBody();
                System.out.println("responseBody : " + responseBody);
                // error that we got from custom error handling
                var expectedErrorMessage = "movieInfo.cast must be a Positive value,movieInfo.name must be present,movieInfo.year must be a Positive value";
                assert responseBody != null;
                assertEquals(expectedErrorMessage, responseBody);
            });

//            .expectBody(MovieInfo.class) // body that we expect
//            .consumeWith(movieInfoEntityExchangeResult -> {
//                var savedMovieInfo = movieInfoEntityExchangeResult.getResponseBody();
//                assert savedMovieInfo != null;
//                assert savedMovieInfo.getMovieInfoId() != null;
//                // check our custom id
//                assertEquals("mockId", savedMovieInfo.getMovieInfoId());
//            });
    }

}
