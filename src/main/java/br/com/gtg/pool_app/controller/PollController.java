package br.com.gtg.pool_app.controller;

import br.com.gtg.pool_app.dto.OptionResultResponse;
import br.com.gtg.pool_app.dto.PollRequest;
import br.com.gtg.pool_app.dto.PollResponse;
import br.com.gtg.pool_app.service.PollService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PollController {
    @Autowired
    private PollService pollService;

    @PostMapping("/polls")
    public ResponseEntity<PollResponse> create(@Valid @RequestBody PollRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(pollService.createPoll(request));
    }
    @GetMapping("/polls/{id}")
    public ResponseEntity<PollResponse> getPolls(@PathVariable UUID id){
        return ResponseEntity.ok(pollService.getPoll(id));
    }
    @GetMapping("/polls/{id}/results")
    public ResponseEntity<List<OptionResultResponse>> getResults(@PathVariable UUID id){
        return ResponseEntity.status(HttpStatus.OK).body(pollService.getResults(id));
    }
}
