package com.learnreactiveprogramming.service;

import com.google.common.collect.ImmutableList;
import lombok.var;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

class FluxAndMonoGeneratorServiceTest {

    FluxAndMonoGeneratorService fluxAndMonoGeneratorService =
        new FluxAndMonoGeneratorService();

    @Test
    void namesFlux() {
        //given

        // when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux();

        //then
        StepVerifier.create(namesFlux)
            //.expectNext("alex", "benjamin", "chloe") // return of namesFlux()
            //.expectNextCount(3) // check length of result
            //// mix expectNext and expectNextCount ////
            .expectNext("alex", "benjamin")  // get 2 element
            .expectNextCount(1) // left 1 data (chloe)
            .verifyComplete();
    }

    @Test
    void namesFlux_map() {

        //when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux_map();

        //then
        StepVerifier.create(namesFlux)
            .expectNext("ALEX", "BENJAMIN", "CHLOE")
            .verifyComplete();

    }

    @Test
    void namesFlux_immutability() {

        //when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux_immutability();

        //then
        StepVerifier.create(namesFlux)
            .expectNext("alex", "benjamin", "chloe")
            .verifyComplete();
    }

    @Test
    void namesFlux_filter() {
        int stringLength = 5;
        //when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux_filter(stringLength);

        //then
        StepVerifier.create(namesFlux)
            .expectNext("8-BENJAMIN") // ALEX and CHLOE has filtered
            .verifyComplete();
    }

    @Test
    void namesFlux_flatmap() {
        int stringLength = 4;
        //when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux_flatmap(stringLength);

        //then
        StepVerifier.create(namesFlux)
            .expectNext("B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E")
            .verifyComplete();
    }

    @Test
    void namesFlux_flatmap_async() {
        int stringLength = 4;
        //when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux_flatmap_async(stringLength);

        //then
        StepVerifier.create(namesFlux)
            //.expectNext("B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E")
            // with the concept of asynchronous, we can't check by the result because it will random.
            // so we only can check the length of the result
            .expectNextCount(13)
            .verifyComplete();

        /**
         * result:
         * 16:14:19.391 [Test worker] DEBUG reactor.util.Loggers$LoggerFactory - Using Slf4j logging framework
         * 16:14:19.421 [Test worker] INFO reactor.Flux.FlatMap.1 - onSubscribe(FluxFlatMap.FlatMapMain)
         * 16:14:19.424 [Test worker] INFO reactor.Flux.FlatMap.1 - request(unbounded)
         * 16:14:19.927 [parallel-1] INFO reactor.Flux.FlatMap.1 - onNext(B)
         * 16:14:20.253 [parallel-2] INFO reactor.Flux.FlatMap.1 - onNext(C)
         * 16:14:20.393 [parallel-3] INFO reactor.Flux.FlatMap.1 - onNext(E)
         * 16:14:20.861 [parallel-5] INFO reactor.Flux.FlatMap.1 - onNext(N)
         * 16:14:21.049 [parallel-4] INFO reactor.Flux.FlatMap.1 - onNext(H)
         * 16:14:21.331 [parallel-6] INFO reactor.Flux.FlatMap.1 - onNext(J)
         * 16:14:21.792 [parallel-8] INFO reactor.Flux.FlatMap.1 - onNext(A)
         * 16:14:21.839 [parallel-7] INFO reactor.Flux.FlatMap.1 - onNext(L)
         * 16:14:22.259 [parallel-1] INFO reactor.Flux.FlatMap.1 - onNext(M)
         * 16:14:22.634 [parallel-2] INFO reactor.Flux.FlatMap.1 - onNext(O)
         * 16:14:22.729 [parallel-3] INFO reactor.Flux.FlatMap.1 - onNext(I)
         * 16:14:23.200 [parallel-5] INFO reactor.Flux.FlatMap.1 - onNext(N)
         * 16:14:23.417 [parallel-4] INFO reactor.Flux.FlatMap.1 - onNext(E)
         * 16:14:23.417 [parallel-4] INFO reactor.Flux.FlatMap.1 - onComplete()
         *
         * */
    }

    @Test
    void namesFlux_concatmap() {
        int stringLength = 4;

        //when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux_concatmap(stringLength);

        //then
        StepVerifier.create(namesFlux)
            .expectNext("B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E")
            //.expectNextCount(13)
            .verifyComplete();
    }

    @Test
    void namesMono_flatMap() {
        int stringLength = 3;

        //when
        var value = fluxAndMonoGeneratorService.namesMono_flatMap(stringLength);

        // then
        StepVerifier.create(value)
            .expectNext(ImmutableList.of("A", "L", "E", "X"))
            //.expectNextCount(13)
            .verifyComplete();
    }

    @Test
    void namesMono_flatMapMany() {
        int stringLength = 3;

        //when
        var value = fluxAndMonoGeneratorService.namesMono_flatMapMany(stringLength);

        // then
        StepVerifier.create(value)
            .expectNext("A", "L", "E", "X")
            .verifyComplete();
    }

    @Test
    void namesFlux_transform() {
        int stringLength = 4;
        //when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux_transform(stringLength);

        //then
        StepVerifier.create(namesFlux)
            .expectNext("B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E")
            .verifyComplete();
    }

    @Test
    void namesFlux_transform_1() {
        // lets scenario this to get EMPTY from the source
        int stringLength = 10;
        //when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux_transform_defaultempty(stringLength);

        //then
        StepVerifier.create(namesFlux)
            //.expectNext("B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E")
            .expectNext("default")
            .verifyComplete();
    }

    @Test
    void namesFlux_transform_switchifempty() {
        // lets scenario this to get EMPTY from the source
        int stringLength = 10;
        //when
        var namesFlux = fluxAndMonoGeneratorService.namesFlux_transform_switchifempty(stringLength);

        //then
        StepVerifier.create(namesFlux)
            //.expectNext("B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E")
            .expectNext("D", "E", "F", "A", "U", "L", "T", "V", "A", "L", "U", "E")
            .verifyComplete();
    }

    @Test
    void explore_concat() {
        //when
        var concatFlux = fluxAndMonoGeneratorService.explore_concat();

        //then
        StepVerifier.create(concatFlux)
            .expectNext("A","B","C","D","E","F")
            .verifyComplete();
    }

    @Test
    void explore_concatwith() {
        //when
        var concatFlux = fluxAndMonoGeneratorService.explore_concatwith();

        //then
        StepVerifier.create(concatFlux)
            .expectNext("A","B","C","D","E","F")
            .verifyComplete();
    }

    @Test
    void explore_concatwith_mono() {
        //when
        var concatFlux = fluxAndMonoGeneratorService.explore_concatwith_mono();

        //then
        StepVerifier.create(concatFlux)
            .expectNext("A","B")
            .verifyComplete();
    }

    @Test
    void explore_merge() {
        //when
        var value = fluxAndMonoGeneratorService.explore_merge();

        //then
        StepVerifier.create(value)
            .expectNext("A", "D", "B", "E", "C", "F")
            .verifyComplete();
    }

    @Test
    void explore_mergeWith() {
        //when
        var value = fluxAndMonoGeneratorService.explore_mergeWith();

        //then
        StepVerifier.create(value)
            .expectNext("A", "D", "B", "E", "C", "F")
            .verifyComplete();
    }

    @Test
    void explore_mergeWith_mono() {
        //when
        var value = fluxAndMonoGeneratorService.explore_mergeWith_mono();

        //then
        StepVerifier.create(value)
            .expectNext("A", "B")
            .verifyComplete();
    }

    @Test
    void explore_mergeSequential() {
        //when
        var value = fluxAndMonoGeneratorService.explore_mergeSequential();

        //then
        StepVerifier.create(value)
            // will return the exact order that we are emerging even if we use delay time
            .expectNext("A","B","C","D","E","F")
            .verifyComplete();
    }

    @Test
    void explore_zip() {
        //when
        var value = fluxAndMonoGeneratorService.explore_zip();

        //then
        StepVerifier.create(value)
            // will return the exact order that we are emerging even if we use delay time
            .expectNext("AD","BE","CF")
            .verifyComplete();
    }

    @Test
    void explore_zip_1() {
        //when
        var value = fluxAndMonoGeneratorService.explore_zip_1();

        //then
        StepVerifier.create(value)
            // will return the exact order that we are emerging even if we use delay time
            .expectNext("AD14","BE25","CF36")
            .verifyComplete();
    }

    @Test
    void explore_zipWith() {
        //when
        var value = fluxAndMonoGeneratorService.explore_zipWith();

        //then
        StepVerifier.create(value)
            .expectNext("AD","BE","CF")
            .verifyComplete();
    }

    @Test
    void explore_zipWith_mono() {
        //when
        var value = fluxAndMonoGeneratorService.explore_zipWith_mono();

        //then
        StepVerifier.create(value)
            .expectNext("AB")
            .verifyComplete();
    }
}