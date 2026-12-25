package br.com.gtg.pool_app.service;


import br.com.gtg.pool_app.dto.PollRequest;
import br.com.gtg.pool_app.dto.PollResponse;

import br.com.gtg.pool_app.repository.OptionRepository;
import br.com.gtg.pool_app.repository.PollRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PollServiceTest {
    @Mock
    private PollRepository pollRepository;
    @InjectMocks
    private PollService pollService;

    private LocalDateTime closesAt;
    private String question;

    @BeforeEach
    void setUp(){
         closesAt = LocalDateTime.now().plusDays(1);
         question = "Qual é a melhor linguagem para desenvolvimento web?";
          }
    @Test
    @DisplayName("Deve criar enquete com sucesso")
    void createPollSuccess(){
        List<String> opt = new ArrayList<>();
        opt.add("JavaScript");
        opt.add("Go");
        opt.add("TypeScript");

        PollRequest req = new PollRequest(question, closesAt, opt);

        when(pollRepository.save(ArgumentMatchers.any())).thenAnswer(returnsFirstArg());

        PollResponse res = pollService.createPoll(req);
        Assertions.assertEquals(question, res.question());
        Assertions.assertEquals(closesAt, res.closesAt());
        List<String> labels = res.options().stream()
                .map(option -> option.label())
                .toList();
        Assertions.assertEquals(opt, labels);
    }
    @Test
    @DisplayName("Deve rejeitar enquete com menos de 2 opções")
    void createOffBoundsLowerBoundPoll(){
        List<String> opt = new ArrayList<>();
        opt.add("JavaScript");
        PollRequest req = new PollRequest(question, closesAt, opt);

        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> pollService.createPoll(req));
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(pollRepository, never()).save(ArgumentMatchers.any());
    }
    @Test
    @DisplayName("Deve rejeitar enquete com mais de 5 opções")
    void createOffBoundsUpperBoundPoll(){
        List<String> opt = new ArrayList<>();
        opt.add("JavaScript");
        opt.add("Java");
        opt.add("Typescript");
        opt.add("Go");
        opt.add("C#");
        opt.add("Python");

        PollRequest req = new PollRequest(question, closesAt, opt);

        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> pollService.createPoll(req));
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(pollRepository, never()).save(ArgumentMatchers.any());
    }
    @Test
    @DisplayName("Deve rejeitar enquete com opções repetidas")
    void repeatedPoll(){
        List<String> opt = new ArrayList<>();
        opt.add("Java");
        opt.add("Java");

        PollRequest req = new PollRequest(question, closesAt, opt);
        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> pollService.createPoll(req));
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(pollRepository, never()).save(ArgumentMatchers.any());
    }
    @Test
    @DisplayName("Deve rejeitar enquetes com mais de 1 semana")
    void maxLimitClosesAt(){
        LocalDateTime eightDays = LocalDateTime.now(ZoneOffset.UTC).plusDays(8);

        PollRequest req = new PollRequest(question, eightDays, List.of("JavaScript", "Go"));

        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> pollService.createPoll(req));
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(pollRepository, never()).save(ArgumentMatchers.any());
    }
    @Test
    @DisplayName("Deve criar enquete com exatamente 1 semana de vencimento")
    void createOneWeekPoll(){
        LocalDateTime oneWeek = LocalDateTime.now(ZoneOffset.UTC).plusDays(7);

        PollRequest req = new PollRequest(question, oneWeek, List.of("JavaScript", "Go"));

        when(pollRepository.save(ArgumentMatchers.any())).thenAnswer(returnsFirstArg());

        PollResponse res = pollService.createPoll(req);
        Assertions.assertEquals(oneWeek, res.closesAt());
    }
}
