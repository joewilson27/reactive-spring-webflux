package com.reactivespring.sinks;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

public class SinksTest {

    @Test
    void sink() {
        // given
        // publisher
        Sinks.Many<Integer> replaySink = Sinks.many().replay().all();
        // replay, anytime a subscriber is connected to it, it's gonna replay all the events

        // when
        // think of this as a producer sending you an on next event, jadi ini
        // dummy data yang kita buat seumpama data ini dikirim dari producer ke subscriber
        replaySink.emitNext(1, Sinks.EmitFailureHandler.FAIL_FAST);
        replaySink.emitNext(2, Sinks.EmitFailureHandler.FAIL_FAST);

        // then
        // subscriber
        // lalu subscriber menerima data tersebut
        Flux<Integer> integerFlux =  replaySink.asFlux();
        integerFlux.subscribe((i) -> {
            System.out.println("Subscriber 1 : " + i);
        });
        // replicate
        Flux<Integer> integerFlux1 =  replaySink.asFlux();
        integerFlux1.subscribe((i) -> {
            System.out.println("Subscriber 2 : " + i);
        });

        // we try to emit data after subscriber is connected
        replaySink.tryEmitNext(3); // this function is a function which already takes care of the error handling
        // after we tested this emitNext, subscriber still get the data

        // so anytime you add a subscriber, it is going to replay all the events that happened with this sync
        Flux<Integer> integerFlux3 =  replaySink.asFlux();
        integerFlux3.subscribe((i) -> {
            System.out.println("Subscriber 3 : " + i);
        });
    }

    @Test
    void sinks_multicast() {
        // given
        Sinks.Many<Integer> multicast = Sinks.many().multicast().onBackpressureBuffer();

        // when
        multicast.emitNext(1, Sinks.EmitFailureHandler.FAIL_FAST);
        multicast.emitNext(2, Sinks.EmitFailureHandler.FAIL_FAST);

        // then
        Flux<Integer> integerFlux =  multicast.asFlux();
        integerFlux.subscribe((i) -> {
            System.out.println("Subscriber 1 : " + i);
        });

        Flux<Integer> integerFlux1 =  multicast.asFlux();
        integerFlux1.subscribe((i) -> {
            System.out.println("Subscriber 2 : " + i);
        }); // this one will receive an event only after the point the subscription happened
        // artinya, subscriber ini hanya akan menerima event setelah subscription ini dibuat, event sebelum dia tidak akan diterima
        // oleh subscriber ini

        multicast.emitNext(3, Sinks.EmitFailureHandler.FAIL_FAST);
        // integerFlux1 akan menerima event 3 ini saja
    }

    @Test
    void sinks_unicast() {
        // UnicastProcessor allows only a single Subscriber
        // given
        Sinks.Many<Integer> unicast = Sinks.many().unicast().onBackpressureBuffer();

        // when
        unicast.emitNext(1, Sinks.EmitFailureHandler.FAIL_FAST);
        unicast.emitNext(2, Sinks.EmitFailureHandler.FAIL_FAST);

        // then
        Flux<Integer> integerFlux =  unicast.asFlux();
        integerFlux.subscribe((i) -> {
            System.out.println("Subscriber 1 : " + i);
        });
        // this subscriber is illegal
        Flux<Integer> integerFlux1 =  unicast.asFlux();
        integerFlux1.subscribe((i) -> {
            System.out.println("Subscriber 2 : " + i);
        });

        unicast.emitNext(3, Sinks.EmitFailureHandler.FAIL_FAST);
    }

}
