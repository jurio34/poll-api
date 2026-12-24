package br.com.gtg.pool_app.service;

import br.com.gtg.pool_app.dto.VoteRequest;
import br.com.gtg.pool_app.model.OptionModel;
import br.com.gtg.pool_app.model.PollModel;
import br.com.gtg.pool_app.model.VoteModel;
import br.com.gtg.pool_app.repository.OptionRepository;
import br.com.gtg.pool_app.repository.PollRepository;
import br.com.gtg.pool_app.repository.VoteRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {
    @Mock
    private VoteRepository voteRepository;
    @Mock
    private PollRepository pollRepository;
    @Mock
    private OptionRepository optionRepository;
    @InjectMocks
    private VoteService voteService;
    private UUID pollId;
    private UUID optionId;
    private PollModel poll;
    private OptionModel opt;
    private VoteRequest req;

    @BeforeEach
    void setUp() {
        pollId = UUID.randomUUID();
        optionId = UUID.randomUUID();

        poll = new PollModel();
        ReflectionTestUtils.setField(poll, "pollId", pollId);
        poll.setClosesAt(LocalDateTime.now().plusDays(1));

        opt = new OptionModel();
        opt.setPoll(poll);

        req = new VoteRequest(optionId, "fulano@gmail.com");
    }

    @Test
    @DisplayName("Voto com sucesso")
    void voteSuccess(){
        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(optionRepository.findById(optionId)).thenReturn(Optional.of(opt));

        voteService.vote(req, pollId);

        verify(voteRepository).saveAndFlush(any(VoteModel.class));
    }

    @Test
    @DisplayName("Deve rejeitar voto com enquete inexistente")
    void voteWithoutPoll(){

        when(pollRepository.findById(pollId)).thenReturn(Optional.empty());
        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> voteService.vote(req, pollId));
        Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(voteRepository, never()).saveAndFlush(any(VoteModel.class));
    }
    @Test
    @DisplayName("Deve rejeitar voto em enquete encerrada")
    void voteClosedPoll(){

        LocalDateTime closesAt = LocalDateTime.now().minusDays(1);
        poll.setClosesAt(closesAt);

        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));

        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> voteService.vote(req, pollId));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());
        verify(voteRepository, never()).saveAndFlush(any(VoteModel.class));
    }
    @Test
    @DisplayName("Deve rejeitar voto sem opção válida")
    void voteWithoutOption(){

        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(optionRepository.findById(optionId)).thenReturn(Optional.empty());

        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> voteService.vote(req, pollId));
        Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

        verify(voteRepository, never()).saveAndFlush(any(VoteModel.class));
    }
    @Test
    @DisplayName("Deve rejeitar voto com opção de outra enquete")
    void voteWithOptionFromOtherPoll(){

        UUID otherPollId = UUID.randomUUID();
        PollModel otherPoll = new PollModel();
        ReflectionTestUtils.setField(otherPoll, "pollId", otherPollId);

        OptionModel opt = new OptionModel();
        opt.setPoll(otherPoll);

        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(optionRepository.findById(optionId)).thenReturn(Optional.of(opt));

        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> voteService.vote(req, pollId));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatusCode());

        verify(voteRepository, never()).saveAndFlush(any(VoteModel.class));
    }
    @Test
    @DisplayName("Deve rejeitar voto com o mesmo email")
    void voteWithRepeatedEmail(){
        when(voteRepository.existsByPollPollIdAndEmail(pollId, req.email())).thenReturn(Boolean.TRUE);
        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(optionRepository.findById(optionId)).thenReturn(Optional.of(opt));

        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> voteService.vote(req, pollId));
        Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(voteRepository, never()).saveAndFlush(any(VoteModel.class));
    }
}
