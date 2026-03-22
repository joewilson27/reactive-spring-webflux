package com.learnreactiveprogramming.service;


import com.google.common.collect.ImmutableList;
import java.time.Duration;
import java.util.Random;
import java.util.function.Function;
import lombok.var;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class FluxAndMonoGeneratorService {

    // publisher
    public Flux<String> namesFlux() {

        // in real life, db or a remote service call
        return Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"))
            .log(); // log each and every event that's happening between subscriber and publisher communication

    }

    public Flux<String> nameFluxAlphabet() {
        return Flux.just("a", "b", "c").log();
    }

    public Mono<String> nameMono() {

        return Mono.just("alex")
            .log();

    }

    public Flux<String> namesFlux_map() {

        // in real life, db or a remote service call
        return Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"))
            .map(String::toUpperCase) // shorthands
            //.map(s -> s.toUpperCase()) // this is the another way to get the same result
            .log(); // log each and every event that's happening between subscriber and publisher communication

    }

    public Flux<String> namesFlux_immutability() {

        var namesFlux = Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"));
        namesFlux.map(String::toUpperCase); // NOT APPLYING toUpperCase because reactive streams are not
        // immutable and this won't make any changes to the original source

        return namesFlux;
    }

    public Mono<String> namesMono_map_filter(int stringLength) {
        return Mono.just("alex")
            .map(String::toUpperCase)
            .filter(s -> s.length() > stringLength);
    }

    public Mono<ImmutableList<String>> namesMono_flatMap(int stringLength) {
        return Mono.just("alex")
            .map(String::toUpperCase)
            .filter(s -> s.length() > stringLength)
            .flatMap(this::splitStringMono)
            .log(); // Mono<ImmutableList of A,L,E,X>
    }

    private Mono<ImmutableList<String>> splitStringMono(String s) {
        var charArray = s.split("");
        var charList = ImmutableList.copyOf(charArray); // ALEX -> [A, L, E, X]
        return Mono.just(charList);
    }

    public Flux<String> namesMono_flatMapMany(int stringLength) {
        return Mono.just("alex")
            .map(String::toUpperCase)
            .filter(s -> s.length() > stringLength)
            .flatMapMany(this::splitString)
            .log();
    }

    public Flux<String> namesFlux_filter(int stringLength) {
        // filter whose length is greater than stringLength
        return Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"))
            .map(String::toUpperCase)
            .filter(s -> s.length() > stringLength)
            .map(s -> s.length() + "-" + s)
            .log();

    }

    public Flux<String> namesFlux_flatmap(int stringLength) {
        // filter whose length is greater than stringLength
        return Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"))
            .map(String::toUpperCase)
            .filter(s -> s.length() > stringLength)
            .flatMap(s -> splitString(s)) // "B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E"
            .log();

    }

    public Flux<String> namesFlux_flatmap_async(int stringLength) {
        // filter whose length is greater than stringLength
        return Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"))
            .map(String::toUpperCase)
            .filter(s -> s.length() > stringLength)
            .flatMap(s -> splitString_withDelay(s)) // "B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E"
            .log();

    }

    public Flux<String> namesFlux_concatmap(int stringLength) {
        // filter whose length is greater than stringLength
        return Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"))
            .map(String::toUpperCase)
            .filter(s -> s.length() > stringLength)
            .concatMap(s -> splitString_withDelay(s)) // "B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E"
            .log();

    }

    public Flux<String> namesFlux_transform(int stringLength) {
        // input Flux<String>, output Flux<String>
        Function<Flux<String>, Flux<String>> filtermap = name ->  name.map(String::toUpperCase)
                .filter(s -> s.length() > stringLength);

        // So what is a benefit that we get out of this?
        // Let's say if you have a similar functionality that's been used ACROSS your project, then you can use
        // this function interface and pass this as a variable.
        // That's a concept of behavior parameterization, that's part of the functional programming.
        // So in the place of Transform, what I'm going to do, I'm going to pass this and then this is going
        // to work as expected.
        // dengan kata lain, kita bisa reuse function dan disimpan pada variable

        return Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"))
            .transform(filtermap)
            .flatMap(s -> splitString(s)) // "B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E"
            .log();

    }

    public Flux<String> namesFlux_transform_defaultempty(int stringLength) {
        // input Flux<String>, output Flux<String>
        Function<Flux<String>, Flux<String>> filtermap = name ->  name.map(String::toUpperCase)
            .filter(s -> s.length() > stringLength);

        return Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"))
            .transform(filtermap)
            .flatMap(s -> splitString(s)) // "B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E"
            // set default value if there's no data to be return
            .defaultIfEmpty("default")
            .log();

    }

    public Flux<String> namesFlux_transform_switchifempty(int stringLength) {
        // input Flux<String>, output Flux<String>
        Function<Flux<String>, Flux<String>> filtermap = name ->  name.map(String::toUpperCase)
            .filter(s -> s.length() > stringLength)
            .flatMap(s -> splitString(s));

        var defaultFlux =  Flux.just("defaultvalue")
            // we also use the filter operator with transform() operators here
            .transform(filtermap); // "D", "E", "F", "A", "U", "L", "T", "V", "A", "L", "U", "E"

        return Flux.fromIterable(ImmutableList.of("alex", "benjamin", "chloe"))
            .transform(filtermap) // "B", "E", "N", "J", "A", "M", "I", "N", "C","H","L","O","E"
            // switchIfEmpty
            .switchIfEmpty(defaultFlux)
            .log();

    }

        public Flux<String> explore_concat() {
            // scenario, we get the data from 2 sources
            var abcFlux = Flux.just("A", "B", "C");
            var defFlux = Flux.just("D", "E", "F");

            // only for reactive Flux (multiple data) because its a static function for Flux
            return Flux.concat(abcFlux, defFlux).log();
        }

    public Flux<String> explore_concatwith() {
        // scenario, we get the data from 2 sources
        var abcFlux = Flux.just("A", "B", "C");
        var defFlux = Flux.just("D", "E", "F");

        return abcFlux.concatWith(defFlux).log();
    }

    public Flux<String> explore_concatwith_mono() {
        // scenario, we get the data from 2 sources
        var aMono = Mono.just("A");
        var bMono = Mono.just("B");

        return aMono.concatWith(bMono).log(); // will create a flux: A, B
    }

    public Flux<String> explore_merge() {
        var abcFlux = Flux.just("A", "B", "C")
            .delayElements(Duration.ofMillis(100)); // will produce every 100ms: A, B, C
        var defFlux = Flux.just("D", "E", "F")
            .delayElements(Duration.ofMillis(125)); // will produce every 125ms: D, E, F
        // will interchangeably A, D, B, E and so on.

        return Flux.merge(abcFlux, defFlux).log();
    }

    public Flux<String> explore_mergeWith() {
        var abcFlux = Flux.just("A", "B", "C")
            .delayElements(Duration.ofMillis(100)); // will produce every 100ms: A, B, C
        var defFlux = Flux.just("D", "E", "F")
            .delayElements(Duration.ofMillis(125)); // will produce every 125ms: D, E, F
        // will interchangeably A, D, B, E and so on.

        return abcFlux.mergeWith(defFlux).log();
    }

    public Flux<String> explore_mergeWith_mono() {
        var aMono = Mono.just("A");
        var bMono = Mono.just("B");

        return aMono.mergeWith(bMono).log();
    }

    public Flux<String> explore_mergeSequential() {
        var abcFlux = Flux.just("A", "B", "C")
            .delayElements(Duration.ofMillis(100));
        var defFlux = Flux.just("D", "E", "F")
            .delayElements(Duration.ofMillis(125));

        // will return the exact order as the emerging data
        return Flux.mergeSequential(abcFlux, defFlux).log();
    }

    public Flux<String> explore_zip() {
        var abcFlux = Flux.just("A", "B", "C");
        var defFlux = Flux.just("D", "E", "F");

        return Flux.zip(abcFlux, defFlux, (first, second) -> first+second).log(); // AD, BE, CF
    }

    public Flux<String> explore_zip_1() {
        var abcFlux = Flux.just("A", "B", "C");
        var defFlux = Flux.just("D", "E", "F");
        var _123Flux = Flux.just("1", "2", "3");
        var _456Flux = Flux.just("4", "5", "6");

        return Flux.zip(abcFlux, defFlux, _123Flux, _456Flux)
            // Tuple4 -> it can be Tuple5, Tuple6 so on depends on your element to zip
            .map(t4 -> t4.getT1()+t4.getT2()+t4.getT3()+t4.getT4()) // "AD14","BE25","CF36"
            .log();
    }

    public Flux<String> explore_zipWith() {
        var abcFlux = Flux.just("A", "B", "C");
        var defFlux = Flux.just("D", "E", "F");

        return abcFlux.zipWith(defFlux, (first, second) -> first+second).log(); // AD, BE, CF
    }

    public Mono<String> explore_zipWith_mono() {
        var aMono = Mono.just("A");
        var bMono = Mono.just("B");

        return aMono.zipWith(bMono)
            .map(t2 -> t2.getT1()+t2.getT2())
            .log();
    }

    public Flux<String> splitString(String name) {
        var charArray = name.split("");
        return Flux.fromArray(charArray);
    }

    public Flux<String> splitString_withDelay(String name) {
        var charArray = name.split("");
        // crete random delay number
        var delay = new Random().nextInt(1000);
        return Flux.fromArray(charArray)
            .delayElements(Duration.ofMillis(delay));
    }

    public static void main(String[] args) {

        FluxAndMonoGeneratorService fluxAndMonoGeneratorService = new FluxAndMonoGeneratorService();

        fluxAndMonoGeneratorService.namesFlux()
            .subscribe(name -> {
               System.out.println("Name is : " + name);
            });

        fluxAndMonoGeneratorService.nameFluxAlphabet()
                .subscribe(alphabet -> {
                    System.out.println("The alphabet is : " + alphabet);
                });

        fluxAndMonoGeneratorService.nameMono()
            .subscribe(name -> {
                System.out.println("Mono name is : " + name);
            });

        fluxAndMonoGeneratorService.namesFlux_filter(5)
            .subscribe(name -> {
                System.out.println("Name is : " + name);
            });
    }
}
