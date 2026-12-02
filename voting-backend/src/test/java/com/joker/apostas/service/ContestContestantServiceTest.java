package com.joker.apostas.service;

import com.joker.apostas.exception.AppException;
import com.joker.apostas.model.Contest;
import com.joker.apostas.model.id.ContestContestantId;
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
    void setResultPublishesTheWinner() {
        when(contestRepository.findById(1L)).thenReturn(Optional.of(contest));
        when(contestContestantRepository.existsById(new ContestContestantId(1L, 10L)))
                .thenReturn(true);
        when(contestRepository.save(any(Contest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Contest result = service.setResult(1L, 10L);

        assertThat(result.getWinnerContestantId()).isEqualTo(10L);
    }

    @Test
    void setResultRejectsContestantNotInTheContest() {
        when(contestRepository.findById(1L)).thenReturn(Optional.of(contest));
        when(contestContestantRepository.existsById(new ContestContestantId(1L, 10L)))
                .thenReturn(false);

        assertThatThrownBy(() -> service.setResult(1L, 10L))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(contestRepository, never()).save(any());
    }

    @Test
    void setResultRejectsUnknownContest() {
        when(contestRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.setResult(1L, 10L))
                .isInstanceOf(AppException.class)
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
