package com.reactivespring.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import lombok.var;
import reactor.test.StepVerifier;

@WebFluxTest(controllers = FluxAndMonoController.class)
@AutoConfigureWebTestClient
class FluxAndMonoControllerTest {

    @Autowired
    WebTestClient webTestClient;

    @Test
    void flux() {

        webTestClient.get()
            .uri("/flux")
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .expectBodyList(Integer.class)
            .hasSize(3);

    }

    @Test
    void flux_approach2() {

        var flux = webTestClient.get()
            .uri("/flux")
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .returnResult(Integer.class)
            .getResponseBody();

        StepVerifier.create(flux)
            .expectNext(1,2,3)
            .verifyComplete();

    }

    @Test
    void stream() {

        var flux = webTestClient.get()
            .uri("/stream")
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .returnResult(Long.class)
            .getResponseBody();

        StepVerifier.create(flux)
            .expectNext(0L, 1L,2L,3L)
            .thenCancel()// in this case, we need to use thenCancel() in order to stop get the result, because the result will always continuously return the data
            .verify();

    }

    @Test
    void flux_approach3() {

        webTestClient.get()
            .uri("/flux")
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .expectBodyList(Integer.class)
            .consumeWith(listEntityExchangeResult -> {
               var responseBody = listEntityExchangeResult.getResponseBody();
               assert (Objects.requireNonNull(responseBody).size() == 3);
            });

    }

    @Test
    void mono() {

        webTestClient.get()
            .uri("/mono")
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .expectBody(String.class)
            .consumeWith(stringEntityExchangeResult -> {
                var responseBody = stringEntityExchangeResult.getResponseBody();
                assertEquals("hello-world", responseBody);
            });

    }
}