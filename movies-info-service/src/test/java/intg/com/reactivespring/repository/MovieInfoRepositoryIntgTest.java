package com.reactivespring.repository;

import static java.util.List.*;
import static org.junit.jupiter.api.Assertions.*;

import com.reactivespring.domain.MovieInfo;
import java.time.LocalDate;
import java.util.List;
import lombok.var;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.test.context.ActiveProfiles;
import com.google.common.collect.ImmutableList;
import reactor.test.StepVerifier;

@DataMongoTest
@ActiveProfiles("test") // --> will automatically use the default profile on yml
class MovieInfoRepositoryIntgTest {

    @Autowired
    MovieInfoRepository movieInfoRepository;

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
        /**
         *
         *  .blockLast(); ??
         *  this gets completed before this test case is going to make this call (next process like findAll()).
         *  If you don't do it, what will happen is that all these calls are asynchronous and non-blocking.That means before even this operation completes, we may be making this find all call and we might not
         *  find any document. So it is recommended to do the block last and then go ahead and invoke this findAll() function
         *  So again, a quick call out here is that blocking calls, these blocking functions, you can only use
         *  it in your test cases. If you try to use it in your actual controller, then spring flux is going to give you some runtime
         *  exceptions. So blocking calls are only allowed in the test cases because whenever you block you're going to block
         *  the thread, which is harmful when you are building reactive APIs.
         */
    }

    // Delete the data after the test case done
    @AfterEach
    void tearDown() {
        movieInfoRepository.deleteAll().block(); // block() --> same things like blockLast()
    }

    @Test
    void findAll() {
        //given

        //when
        var moviesInfoFlux = movieInfoRepository.findAll().log();

        //then
        StepVerifier.create(moviesInfoFlux)
            .expectNextCount(3)
            .verifyComplete();
    }

    @Test
    void findById() {
        //given

        //when
        var moviesInfoMono = movieInfoRepository.findById("abc").log();

        //then
        StepVerifier.create(moviesInfoMono)
            //.expectNextCount(1)
            .assertNext(movieInfo -> {
                assertEquals("Dark Knight Rises", movieInfo.getName());
            })
            .verifyComplete();
    }

    @Test
    void saveMovieInfo() {
        //given
        var movieInfo = new MovieInfo(null, "Batman Begins1", 2005,
            ImmutableList.of("Christian Bale", "Michael Cane"), LocalDate.parse("2005-06-15"));

        //when
        var moviesInfoMono = movieInfoRepository.save(movieInfo).log();

        //then
        StepVerifier.create(moviesInfoMono)
            //.expectNextCount(1)
            .assertNext(movieInfo1 -> {
                assertNotNull(movieInfo1.getMovieInfoId());
                assertEquals("Batman Begins1", movieInfo1.getName());
            })
            .verifyComplete();
    }

    @Test
    void updateMovieInfo() {
        //given
        var movieInfo = movieInfoRepository.findById("abc").block();
        movieInfo.setYear(2021);

        //when
        var moviesInfoMono = movieInfoRepository.save(movieInfo).log();

        //then
        StepVerifier.create(moviesInfoMono)
            //.expectNextCount(1)
            .assertNext(movieInfo1 -> {
                assertEquals(2021, movieInfo1.getYear());
            })
            .verifyComplete();
    }

    @Test
    void deleteMovieInfo() {
        //given

        //when
        movieInfoRepository.deleteById("abc").block(); // because it's asyn, we use block() to block before its used in the next process
        var moviesInfoFlux = movieInfoRepository.findAll().log();

        //then
        StepVerifier.create(moviesInfoFlux)
            .expectNextCount(2)// so basically the data is 2 because we have deleted one data
            .verifyComplete();
    }

    @Test
    void findByYear() {
        //given

        //when
        var moviesInfoFlux = movieInfoRepository.findByYear(2005).log();

        //then
        StepVerifier.create(moviesInfoFlux)
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void findByName() {
        //given

        //when
        var moviesInfoFlux = movieInfoRepository.findByName("Batman Begins").log();

        //then
        StepVerifier.create(moviesInfoFlux)
                .expectNextCount(1)
                .verifyComplete();
    }

}