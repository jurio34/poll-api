package br.com.gtg.pool_app.integration;


import br.com.gtg.pool_app.dto.OptionResultResponse;
import br.com.gtg.pool_app.dto.PollRequest;
import br.com.gtg.pool_app.dto.PollResponse;
import br.com.gtg.pool_app.dto.VoteRequest;
import br.com.gtg.pool_app.model.OptionModel;
import br.com.gtg.pool_app.model.PollModel;
import br.com.gtg.pool_app.model.VoteModel;
import br.com.gtg.pool_app.repository.OptionRepository;
import br.com.gtg.pool_app.repository.PollRepository;
import br.com.gtg.pool_app.repository.VoteRepository;
import br.com.gtg.pool_app.service.PollService;
import br.com.gtg.pool_app.service.VoteService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@Testcontainers
public class PollVoteIntegrationTest {
   @Container
   @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

   @Autowired
    VoteRepository voteRepository;
   @Autowired
    PollRepository pollRepository;
   @Autowired
    OptionRepository optionRepository;
   @Autowired
    PollService pollService;
   @Autowired
    VoteService voteService;

    private PollResponse poll;



    @BeforeEach
    void setUp() {
        PollRequest request = new PollRequest(
                "Qual é a melhor linguagem para desenvolvimento web?",
                LocalDateTime.now().plusDays(1),
                List.of("JavaScript", "Go", "TypeScript"));
        poll = pollService.createPoll(request);
    }

   @Test
    void connEstablished(){
       assertThat(postgres.isCreated()).isTrue();
       assertThat(postgres.isRunning()).isTrue();
   }
   @Test
    void duplicateVotes(){
        PollModel pollEntity = pollRepository.findById(poll.pollId()).orElseThrow();
        OptionModel optEntity = optionRepository.findById(poll.options().get(0).optionId())
                .orElseThrow();

       VoteModel vote1 = new VoteModel();
       vote1.setPoll(pollEntity);
       vote1.setOption(optEntity);
       vote1.setEmail("fulano@gmail.com");
       voteRepository.saveAndFlush(vote1);

       VoteModel vote2 = new VoteModel();
       vote2.setPoll(pollEntity);
       vote2.setOption(optEntity);
       vote2.setEmail("fulano@gmail.com");

       Assertions.assertThrows(
               DataIntegrityViolationException.class,
               () -> voteRepository.saveAndFlush(vote2));
   }
    @Test
    void shouldCountVotesOnlyForRequestedPoll() {
        PollResponse otherPoll = pollService.createPoll(new PollRequest(
                "Outra enquete",
                LocalDateTime.now().plusDays(1),
                List.of("A", "B")));

        UUID javascript = poll.options().get(0).optionId();
        UUID go = poll.options().get(1).optionId();


        voteService.vote(new VoteRequest(javascript, "a@gmail.com"), poll.pollId());
        voteService.vote(new VoteRequest(javascript, "b@gmail.com"), poll.pollId());
        voteService.vote(new VoteRequest(go, "c@gmail.com"), poll.pollId());


        voteService.vote(new VoteRequest(otherPoll.options().get(0).optionId(), "a@gmail.com"), otherPoll.pollId());

        List<OptionResultResponse> results = pollService.getResults(poll.pollId());


        Assertions.assertEquals(3, results.size());

        for (OptionResultResponse result : results) {
            if (result.label().equals("JavaScript")) {
                Assertions.assertEquals(2L, result.votes());
            }
            if (result.label().equals("Go")) {
                Assertions.assertEquals(1L, result.votes());
            }
            if (result.label().equals("TypeScript")) {
                Assertions.assertEquals(0L, result.votes());
            }
        }
    }
}
