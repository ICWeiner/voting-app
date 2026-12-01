package com.joker.apostas.controller;

import com.joker.apostas.dto.CreateVoteDto;
import com.joker.apostas.dto.VoteDto;
import com.joker.apostas.model.Vote;
import com.joker.apostas.service.VoteService;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vote")
public class VoteController {

    private static final Logger log = LoggerFactory.getLogger(VoteController.class);

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    /**
     * Casts a vote in a contest. The username is taken from the authenticated
     * principal, never from the request body.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<VoteDto> submitVote(@Valid @RequestBody CreateVoteDto dto,
            Authentication authentication) {
        log.info("User '{}' is voting in contest {}", authentication.getName(), dto.getContestId());
        Vote vote = voteService.submitVote(authentication.getName(), dto.getContestId(),
                dto.getContestantId());
        return ResponseEntity.ok(toDto(vote));
    }

    /**
     * Returns the vote the current user has cast in a contest, or 204 No Content
     * if they have not voted yet.
     */
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<VoteDto> getMyVote(@RequestParam Long contestId,
            Authentication authentication) {
        return voteService.getUserVote(authentication.getName(), contestId)
                .map(vote -> ResponseEntity.ok(toDto(vote)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    private VoteDto toDto(Vote vote) {
        return VoteDto.builder()
                .id(vote.getId())
                .contestId(vote.getContest().getId())
                .contestantId(vote.getContestant().getId())
                .date(vote.getDate())
                .build();
    }
}
