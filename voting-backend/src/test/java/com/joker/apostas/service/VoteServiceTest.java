package com.joker.apostas.service;

import com.joker.apostas.exception.AppException;
import com.joker.apostas.model.Contest;
import com.joker.apostas.model.ContestContestant;
import com.joker.apostas.model.Contestant;
import com.joker.apostas.model.Vote;
import com.joker.apostas.model.id.ContestContestantId;
import com.joker.apostas.repository.ContestContestantRepository;
import com.joker.apostas.repository.VoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
    private ContestContestantRepository contestContestantRepository;

    @InjectMocks
    private VoteService voteService;

    private static final String USERNAME = "diogo";
    private static final Long CONTEST_ID = 1L;
    private static final Long CONTESTANT_ID = 10L;

    private Contest contest;
    private Contestant contestant;
    private ContestContestant contestContestant;

    @BeforeEach
    void setUp() {
        contest = new Contest();
        contest.setId(CONTEST_ID);
        contestant = new Contestant();
        contestant.setId(CONTESTANT_ID);
        contestContestant = new ContestContestant(contest, contestant, false);
    }

    @Test
    void submitVoteSavesVoteAndIncrementsVoteCount() {
        when(contestContestantRepository.findById(new ContestContestantId(CONTEST_ID, CONTESTANT_ID)))
                .thenReturn(Optional.of(contestContestant));
        when(voteRepository.findByUsernameAndContestId(USERNAME, CONTEST_ID))
                .thenReturn(Optional.empty());
        when(voteRepository.save(any(Vote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vote vote = voteService.submitVote(USERNAME, CONTEST_ID, CONTESTANT_ID);

        assertThat(vote.getUsername()).isEqualTo(USERNAME);
        assertThat(vote.getContest()).isEqualTo(contest);
        assertThat(vote.getContestant()).isEqualTo(contestant);
        assertThat(vote.getDate()).isNotNull();

        ArgumentCaptor<ContestContestant> captor = ArgumentCaptor.forClass(ContestContestant.class);
        verify(contestContestantRepository).save(captor.capture());
        assertThat(captor.getValue().getVoteCount()).isEqualTo(1);
    }

    @Test
    void submitVoteRejectsSecondVoteInSameContest() {
        when(contestContestantRepository.findById(new ContestContestantId(CONTEST_ID, CONTESTANT_ID)))
                .thenReturn(Optional.of(contestContestant));
        when(voteRepository.findByUsernameAndContestId(USERNAME, CONTEST_ID))
                .thenReturn(Optional.of(new Vote(USERNAME, contest, contestant, LocalDate.now())));

        assertThatThrownBy(() -> voteService.submitVote(USERNAME, CONTEST_ID, CONTESTANT_ID))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("Já votou")
                .extracting("status")
                .isEqualTo(HttpStatus.CONFLICT);

        verify(voteRepository, never()).save(any());
        verify(contestContestantRepository, never()).save(any());
    }

    @Test
    void submitVoteRejectsUnknownContestContestant() {
        when(contestContestantRepository.findById(new ContestContestantId(CONTEST_ID, CONTESTANT_ID)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.submitVote(USERNAME, CONTEST_ID, CONTESTANT_ID))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(voteRepository, never()).save(any());
    }

    @Test
    void submitVoteRejectsVotingTwiceForDifferentContestantInSameContest() {
        Long otherContestantId = 11L;
        when(contestContestantRepository.findById(new ContestContestantId(CONTEST_ID, otherContestantId)))
                .thenReturn(Optional.of(contestContestant));
        when(voteRepository.findByUsernameAndContestId(USERNAME, CONTEST_ID))
                .thenReturn(Optional.of(new Vote(USERNAME, contest, contestant, LocalDate.now())));

        assertThatThrownBy(() -> voteService.submitVote(USERNAME, CONTEST_ID, otherContestantId))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void getUserVoteDelegatesToRepository() {
        Vote existing = new Vote(USERNAME, contest, contestant, LocalDate.now());
        when(voteRepository.findByUsernameAndContestId(USERNAME, CONTEST_ID))
                .thenReturn(Optional.of(existing));

        Optional<Vote> result = voteService.getUserVote(USERNAME, CONTEST_ID);

        assertThat(result).contains(existing);
    }
}
