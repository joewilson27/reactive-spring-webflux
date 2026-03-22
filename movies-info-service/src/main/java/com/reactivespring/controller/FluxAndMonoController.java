package com.reactivespring.controller;

import java.time.Duration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
public class FluxAndMonoController {

    @GetMapping("/flux")
    public Flux<Integer> flux(){

        return Flux.just(1,2,3)
            .log();
    }

    @GetMapping("/mono")
    public Mono<String> helloWorldMono(){

        return Mono.just("hello-world")
            .log();

    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE) // TEXT_EVENT_STREAM_VALUE -> What this is going to do is this is going to instruct this endpoint to produce a stream of data to the client.
    public Flux<Long> stream(){

        /***
         * What this is going to do is this is going to continuously send some events with the interval that you
         * are going to pass as an argument to this function.
         * So it takes in the duration class, which is part of the Java dot time package, and then you can provide
         * a duration of seconds. One So what this is going to do is for every second, it is going to continuously send the value to
         * the client.
         */
        return Flux.interval(Duration.ofSeconds(1))
            .log();

    }
}