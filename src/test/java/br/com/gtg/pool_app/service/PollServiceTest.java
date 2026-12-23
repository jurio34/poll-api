package br.com.gtg.pool_app.service;


import br.com.gtg.pool_app.dto.PollRequest;
import br.com.gtg.pool_app.dto.PollResponse;

import br.com.gtg.pool_app.repository.OptionRepository;
import br.com.gtg.pool_app.repository.PollRepository;
import org.junit.jupiter.api.Assertions;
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


    @Test
    @DisplayName("Deve criar enquete com sucesso")
    void createPollSuccess(){
        List<String> opt = new ArrayList<>();
        opt.add("JavaScript");
        opt.add("Go");
        opt.add("TypeScript");
        LocalDateTime closesAt = LocalDateTime.now().plusDays(1);
        PollRequest req = new PollRequest("Qual é a melhor linguagem para desenvolvimento web?", closesAt, opt);

        when(pollRepository.save(ArgumentMatchers.any())).thenAnswer(returnsFirstArg());

        PollResponse res = pollService.createPoll(req);
        Assertions.assertEquals("Qual é a melhor linguagem para desenvolvimento web?", res.question());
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

        LocalDateTime closesAt = LocalDateTime.now().plusDays(1);
        PollRequest req = new PollRequest("Qual é a melhor linguagem para desenvolvimento web?", closesAt, opt);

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

        LocalDateTime closesAt = LocalDateTime.now().plusDays(1);
        PollRequest req = new PollRequest("Qual é a melhor linguagem para desenvolvimento web?", closesAt, opt);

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
        LocalDateTime closesAt = LocalDateTime.now().plusDays(1);
        PollRequest req = new PollRequest("Qual é a melhor linguagem para desenvolvimento web?", closesAt, opt);
        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> pollService.createPoll(req));
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(pollRepository, never()).save(ArgumentMatchers.any());
    }

}
