package com.joker.apostas.service;

import com.joker.apostas.exception.AppException;
import com.joker.apostas.model.Contest;
import com.joker.apostas.model.PrizeLadder;
import com.joker.apostas.model.Vote;
import com.joker.apostas.repository.ContestRepository;
import com.joker.apostas.repository.VoteRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class VoteService {

    private static final Logger log = LoggerFactory.getLogger(VoteService.class);

    private final VoteRepository voteRepository;
    private final ContestRepository contestRepository;

    public VoteService(VoteRepository voteRepository, ContestRepository contestRepository) {
        this.voteRepository = voteRepository;
        this.contestRepository = contestRepository;
    }

    /**
     * Records a user's bet on the final prize value that the contest's team
     * will win. Each user may bet once per contest, on a single value of the
     * {@link PrizeLadder}.
     */
    @Transactional
    public Vote submitVote(String username, Long contestId, Integer prize) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new AppException("Concurso não encontrado.", HttpStatus.NOT_FOUND));

        if (!PrizeLadder.isValid(prize)) {
            throw new AppException("Valor de aposta inválido.", HttpStatus.BAD_REQUEST);
        }

        if (contest.getPrize() != null) {
            // the result is already published: betting is closed, not just hidden in the UI
            throw new AppException("As apostas neste concurso estão encerradas.", HttpStatus.CONFLICT);
        }

        if (voteRepository.findByUsernameAndContestId(username, contestId).isPresent()) {
            throw new AppException("Já apostou neste concurso.", HttpStatus.CONFLICT);
        }

        Vote vote = voteRepository.save(new Vote(username, contest, prize, LocalDate.now()));
        log.info("User '{}' bet {} EUR on contest '{}'", username, prize, contestId);
        return vote;
    }

    /** Returns the bet the given user has placed on a contest, if any. */
    public Optional<Vote> getUserVote(String username, Long contestId) {
        return voteRepository.findByUsernameAndContestId(username, contestId);
    }
}
