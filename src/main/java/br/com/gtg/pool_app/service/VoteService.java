package br.com.gtg.pool_app.service;

import br.com.gtg.pool_app.dto.VoteRequest;
import br.com.gtg.pool_app.model.OptionModel;
import br.com.gtg.pool_app.model.PollModel;
import br.com.gtg.pool_app.model.VoteModel;
import br.com.gtg.pool_app.repository.OptionRepository;
import br.com.gtg.pool_app.repository.PollRepository;
import br.com.gtg.pool_app.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;
@Service
public class VoteService {
    @Autowired
    private PollRepository pollRepository;
    @Autowired
    private VoteRepository voteRepository;
    @Autowired
    private OptionRepository optionRepository;
    @Transactional
    public void vote(VoteRequest request, UUID pollId){
        PollModel poll = pollRepository.findById(pollId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "enquete não encontrada"));
        if (LocalDateTime.now().isAfter(poll.getClosesAt())){
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "enquete já encerrada");
        }
      OptionModel option = optionRepository.findById(request.optionId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "opção inválida"));
      if(!option.getPoll().getPollId().equals(pollId)){
          throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "opção pertencente a outra enquete");
      }

        if(voteRepository.existsByPollPollIdAndEmail(pollId, request.email())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "o email já possui voto na enquete");
        }

        VoteModel vote = new VoteModel();
        vote.setOption(option);
        vote.setEmail(request.email());
        vote.setPoll(poll);

        try {
            voteRepository.saveAndFlush(vote);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "o email já possui voto na enquete");
        }
    }
}
