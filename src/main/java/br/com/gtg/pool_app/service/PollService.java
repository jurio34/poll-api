package br.com.gtg.pool_app.service;

import br.com.gtg.pool_app.dto.OptionResponse;
import br.com.gtg.pool_app.dto.OptionResultResponse;
import br.com.gtg.pool_app.dto.PollRequest;
import br.com.gtg.pool_app.dto.PollResponse;
import br.com.gtg.pool_app.model.OptionModel;
import br.com.gtg.pool_app.model.PollModel;
import br.com.gtg.pool_app.repository.OptionRepository;
import br.com.gtg.pool_app.repository.PollRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class PollService {
    @Autowired
    private PollRepository pollRepository;
    @Autowired
    private OptionRepository optionRepository;

    private static final Duration MAX_DURATION = Duration.ofDays(7);
    private static final Duration CLOCK_TOLERANCE = Duration.ofMinutes(5);

    @Transactional
    public PollResponse createPoll(PollRequest request){
        Set<String> uniqueOptions = new HashSet<>(request.options());
        LocalDateTime limit = LocalDateTime.now(ZoneOffset.UTC)
                .plus(MAX_DURATION)
                .plus(CLOCK_TOLERANCE);
        if(request.closesAt().isAfter(limit)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "o tempo máximo da enquete é de 1 semana");
        }

        if(request.options().size() < 2 || request.options().size() > 5){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "a enquete precisa ter pelo menos 2 opções e no máximo 5");
        }
        if (uniqueOptions.size() != request.options().size()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "a enquete não pode ter opções repetidas!");
        }
        PollModel poll = new PollModel();
        poll.setQuestion(request.question());
        poll.setClosesAt(request.closesAt());
        List<OptionModel> optionList = new ArrayList<>();

        for (String label : request.options()){
            OptionModel option = new OptionModel();
            option.setLabel(label);
            option.setPoll(poll);
            optionList.add(option);
        }

        poll.setOptions(optionList);

        PollModel saved = pollRepository.save(poll);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PollResponse getPoll(UUID pollId){
        PollModel poll = pollRepository.findById(pollId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "enquete não encontrada"));
        return toResponse(poll);
    }
    private PollResponse toResponse(PollModel poll){
        return new PollResponse(poll.getPollId(), poll.getQuestion(), poll.getCreatedAt(), poll.getClosesAt(), poll.getOptions().stream()
                .map(option -> new OptionResponse(option.getOptionsId(), option.getLabel()))
                .toList());
    }
    public List<OptionResultResponse> getResults(UUID pollId){
        if(!pollRepository.existsById(pollId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "enquete não encontrada");
        }
        return optionRepository.findResultsByPollId(pollId);
    }
}
