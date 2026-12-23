package br.com.gtg.pool_app.controller;

import br.com.gtg.pool_app.dto.VoteRequest;
import br.com.gtg.pool_app.service.VoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class VoteController {
    @Autowired
    private VoteService voteService;
    @PostMapping("/polls/{id}/votes")
    public ResponseEntity<Void> votePoll(@PathVariable UUID id,@Valid @RequestBody VoteRequest request){
        voteService.vote(request, id);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
