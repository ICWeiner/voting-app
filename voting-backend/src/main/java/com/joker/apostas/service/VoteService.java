package com.joker.apostas.service;

import com.joker.apostas.exception.AppException;
import com.joker.apostas.model.ContestContestant;
import com.joker.apostas.model.Vote;
import com.joker.apostas.model.id.ContestContestantId;
import com.joker.apostas.repository.ContestContestantRepository;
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
    private final ContestContestantRepository contestContestantRepository;

    public VoteService(VoteRepository voteRepository, ContestContestantRepository contestContestantRepository) {
        this.voteRepository = voteRepository;
        this.contestContestantRepository = contestContestantRepository;
    }

    /**
     * Casts a vote for one contestant of a contest on behalf of the given user.
     *
     * <p>The vote is bound to the (contest, contestant) pair through the
     * {@link ContestContestant} join entity, and each user may vote at most
     * once per contest. The aggregate tally is kept in sync on the join entity.</p>
     */
    @Transactional
    public Vote submitVote(String username, Long contestId, Long contestantId) {
        ContestContestantId id = new ContestContestantId(contestId, contestantId);
        ContestContestant contestContestant = contestContestantRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        "Esse concorrente não faz parte deste concurso.",
                        HttpStatus.NOT_FOUND));

        if (voteRepository.findByUsernameAndContestId(username, contestId).isPresent()) {
            throw new AppException("Já votou neste concurso.", HttpStatus.CONFLICT);
        }

        Vote vote = voteRepository.save(new Vote(username, contestContestant.getContest(),
                contestContestant.getContestant(), LocalDate.now()));

        contestContestant.setVoteCount(contestContestant.getVoteCount() + 1);
        contestContestantRepository.save(contestContestant);

        log.info("User '{}' voted for contestant '{}' in contest '{}'",
                username, contestantId, contestId);
        return vote;
    }

    /** Returns the vote the given user has cast in a contest, if any. */
    public Optional<Vote> getUserVote(String username, Long contestId) {
        return voteRepository.findByUsernameAndContestId(username, contestId);
    }
}
