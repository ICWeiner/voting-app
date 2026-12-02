package com.joker.apostas.service;

import com.joker.apostas.exception.AppException;
import com.joker.apostas.model.Contest;
import com.joker.apostas.repository.ContestContestantRepository;
import com.joker.apostas.repository.ContestRepository;
import com.joker.apostas.repository.ContestantRepository;
import com.joker.apostas.repository.VoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContestContestantServiceTest {

    @Mock
    private ContestRepository contestRepository;

    @Mock
    private ContestantRepository contestantRepository;

    @Mock
    private ContestContestantRepository contestContestantRepository;

    @Mock
    private VoteRepository voteRepository;

    @InjectMocks
    private ContestContestantService service;

    private Contest contest;

    @BeforeEach
    void setUp() {
        contest = new Contest();
        contest.setId(1L);
        contest.setTitle("Joker - Episódio de teste");
    }

    @Test
    void setResultPublishesTheFinalPrize() {
        when(contestRepository.findById(1L)).thenReturn(Optional.of(contest));
        when(contestRepository.save(any(Contest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Contest result = service.setResult(1L, 3000);

        assertThat(result.getPrize()).isEqualTo(3000);
    }

    @Test
    void setResultRejectsValueOutsideTheLadder() {
        when(contestRepository.findById(1L)).thenReturn(Optional.of(contest));

        assertThatThrownBy(() -> service.setResult(1L, 250))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.BAD_REQUEST);

        verify(contestRepository, never()).save(any());
    }

    @Test
    void setResultIsWriteOnce() {
        contest.setPrize(3000); // result already published
        when(contestRepository.findById(1L)).thenReturn(Optional.of(contest));

        assertThatThrownBy(() -> service.setResult(1L, 50000))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("já foi publicado")
                .extracting("status")
                .isEqualTo(HttpStatus.CONFLICT);

        verify(contestRepository, never()).save(any());
    }

    @Test
    void deleteContestRemovesVotesButKeepsContestants() {
        contest.setId(1L);
        com.joker.apostas.model.Contestant contestant = new com.joker.apostas.model.Contestant();
        contestant.setId(10L);
        com.joker.apostas.model.ContestContestant cc = new com.joker.apostas.model.ContestContestant(
                contest, contestant, false);
        contest.setContestContestants(java.util.List.of(cc));
        when(contestRepository.findById(1L)).thenReturn(Optional.of(contest));

        service.deleteContest(1L);

        verify(voteRepository).deleteByContestId(1L);
        // the contestant row must survive: it may belong to other contests
        verify(contestantRepository, never()).delete(any());
        verify(contestRepository).delete(contest);
    }

    @Test
    void setResultRejectsUnknownContest() {
        when(contestRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.setResult(1L, 3000))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
