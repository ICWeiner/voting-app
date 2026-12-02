package com.joker.apostas.service;

import com.joker.apostas.exception.AppException;
import com.joker.apostas.model.Contest;
import com.joker.apostas.model.Vote;
import com.joker.apostas.repository.ContestRepository;
import com.joker.apostas.repository.VoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private ContestRepository contestRepository;

    @InjectMocks
    private VoteService voteService;

    private static final String USERNAME = "diogo";
    private static final Long CONTEST_ID = 1L;

    private Contest contest;

    @BeforeEach
    void setUp() {
        contest = new Contest();
        contest.setId(CONTEST_ID);
    }

    @Test
    void submitVoteSavesTheBet() {
        when(contestRepository.findById(CONTEST_ID)).thenReturn(Optional.of(contest));
        when(voteRepository.findByUsernameAndContestId(USERNAME, CONTEST_ID))
                .thenReturn(Optional.empty());
        when(voteRepository.save(any(Vote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vote vote = voteService.submitVote(USERNAME, CONTEST_ID, 3000);

        assertThat(vote.getUsername()).isEqualTo(USERNAME);
        assertThat(vote.getContest()).isEqualTo(contest);
        assertThat(vote.getPrize()).isEqualTo(3000);
        assertThat(vote.getDate()).isNotNull();
    }

    @Test
    void submitVoteRejectsSecondBetInSameContest() {
        when(contestRepository.findById(CONTEST_ID)).thenReturn(Optional.of(contest));
        when(voteRepository.findByUsernameAndContestId(USERNAME, CONTEST_ID))
                .thenReturn(Optional.of(new Vote(USERNAME, contest, 1000, LocalDate.now())));

        assertThatThrownBy(() -> voteService.submitVote(USERNAME, CONTEST_ID, 3000))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("Já apostou")
                .extracting("status")
                .isEqualTo(HttpStatus.CONFLICT);

        verify(voteRepository, never()).save(any());
    }

    @Test
    void submitVoteRejectsValueOutsideTheLadder() {
        when(contestRepository.findById(CONTEST_ID)).thenReturn(Optional.of(contest));

        assertThatThrownBy(() -> voteService.submitVote(USERNAME, CONTEST_ID, 1500))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("inválido")
                .extracting("status")
                .isEqualTo(HttpStatus.BAD_REQUEST);

        verify(voteRepository, never()).save(any());
    }

    @Test
    void submitVoteAcceptsTheZeroPrize() {
        when(contestRepository.findById(CONTEST_ID)).thenReturn(Optional.of(contest));
        when(voteRepository.findByUsernameAndContestId(USERNAME, CONTEST_ID))
                .thenReturn(Optional.empty());
        when(voteRepository.save(any(Vote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vote vote = voteService.submitVote(USERNAME, CONTEST_ID, 0);

        assertThat(vote.getPrize()).isZero();
    }

    @Test
    void submitVoteRejectsUnknownContest() {
        when(contestRepository.findById(CONTEST_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.submitVote(USERNAME, CONTEST_ID, 3000))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(voteRepository, never()).save(any());
    }

    @Test
    void submitVoteRejectsBetAfterTheResultIsPublished() {
        contest.setPrize(3000); // result already published
        when(contestRepository.findById(CONTEST_ID)).thenReturn(Optional.of(contest));

        assertThatThrownBy(() -> voteService.submitVote(USERNAME, CONTEST_ID, 50000))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("encerradas")
                .extracting("status")
                .isEqualTo(HttpStatus.CONFLICT);

        verify(voteRepository, never()).save(any());
    }

    @Test
    void getUserVoteDelegatesToRepository() {
        Vote existing = new Vote(USERNAME, contest, 50000, LocalDate.now());
        when(voteRepository.findByUsernameAndContestId(USERNAME, CONTEST_ID))
                .thenReturn(Optional.of(existing));

        Optional<Vote> result = voteService.getUserVote(USERNAME, CONTEST_ID);

        assertThat(result).contains(existing);
    }
}
