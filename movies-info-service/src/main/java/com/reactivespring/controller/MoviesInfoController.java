package com.reactivespring.controller;

import com.reactivespring.domain.MovieInfo;
import com.reactivespring.service.MoviesInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import javax.validation.Valid;

// ANNOTATED CONTROLLER
@RestController
@RequestMapping("/v1")
@Slf4j
public class MoviesInfoController {

    private MoviesInfoService moviesInfoService;

    //Sinks.Many<MovieInfo> moviesInfoSink = Sinks.many().replay().all();
    Sinks.Many<MovieInfo> moviesInfoSink = Sinks.many().replay().latest(); // new subscriber will only get the latest event

    public MoviesInfoController(MoviesInfoService moviesInfoService) {
        this.moviesInfoService = moviesInfoService;
    }

//    @GetMapping("/movieinfos")
//    public Flux<MovieInfo> getAllMovieInfos(){
//        return moviesInfoService.getAllMovieInfos().log();
//    }

//    @GetMapping("/movieinfos")
//    public Mono<ResponseEntity<Flux<MovieInfo>>> getAllMovieInfos(){
//        return Mono.just(ResponseEntity.ok().body(moviesInfoService.getAllMovieInfos().log()));
//    }

    @GetMapping("/movieinfos")
    public Flux<MovieInfo> getAllMovieInfos(
            @RequestParam(value = "year", required = false) Integer year){
        log.info("year is: {}", year);
        if (year != null) {
            return moviesInfoService.getMovieInfoByYear(year).log();
        }
        return moviesInfoService.getAllMovieInfos().log();
    }

    @GetMapping("/movieinfos/{id}")
    public Mono<ResponseEntity<MovieInfo>> getMovieInfoById(@PathVariable String id){
        return moviesInfoService.getMovieInfoById(id).map(movieInfo ->
                    ResponseEntity.ok().body(movieInfo))
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()))
                .log();
    }

    @GetMapping(value = "/movieinfos/stream", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<MovieInfo> movieInfoStream(){
        return moviesInfoSink.asFlux().log();
    }

    @PostMapping("/movieinfos")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<MovieInfo> addMovieInfo(@RequestBody @Valid MovieInfo movieInfo){
        // add @Valid annotation to run the validation in our model that has been set
        return moviesInfoService.addMovieInfo(movieInfo)
                .doOnNext(savedInfo -> moviesInfoSink.tryEmitNext(savedInfo));

        // publish that movie to something
        // subscriber to this movie info
    }

    @PutMapping("/movieinfos/{id}")
    public Mono<ResponseEntity<MovieInfo>> updateMovieInfo(@RequestBody MovieInfo updatedMovieInfo,
        @PathVariable String id){
        return moviesInfoService.updateMovieInfo(updatedMovieInfo, id)
            .map(movieInfo -> {
                return ResponseEntity.ok().body(movieInfo);
            })
            .switchIfEmpty(Mono.just(ResponseEntity.notFound().build())) // handling if data not found
            .log();
    }

    @DeleteMapping("/movieinfos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // becase the deleted data has no content anymore
    public Mono<Void> deleteMovieInfo(@PathVariable String id){
        return moviesInfoService.deleteMovieInfo(id);
    }

}
