package com.joker.apostas.service;

import com.joker.apostas.dto.CreateContestContestantDto;
import com.joker.apostas.dto.CreateContestDto;
import com.joker.apostas.dto.CreateContestantDto;
import com.joker.apostas.exception.AppException;
import com.joker.apostas.model.Contest;
import com.joker.apostas.model.ContestContestant;
import com.joker.apostas.model.Contestant;
import com.joker.apostas.model.PrizeLadder;
import com.joker.apostas.model.id.ContestContestantId;
import com.joker.apostas.repository.ContestContestantRepository;
import com.joker.apostas.repository.ContestRepository;
import com.joker.apostas.repository.ContestantRepository;
import com.joker.apostas.repository.VoteRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ContestContestantService {

    private final ContestRepository contestRepository;
    private final ContestantRepository contestantRepository;
    private final ContestContestantRepository contestContestantRepository;
    private final VoteRepository voteRepository;

    public ContestContestantService(ContestRepository contestRepository,
                             ContestantRepository contestantRepository,
                             ContestContestantRepository contestContestantRepository,
                             VoteRepository voteRepository) {
        this.contestRepository = contestRepository;
        this.contestantRepository = contestantRepository;
        this.contestContestantRepository = contestContestantRepository;
        this.voteRepository = voteRepository;
    }

    public Contest getContestById(Long id) {
        return contestRepository.findById(id)
            .orElseThrow(() -> new AppException("Concurso não encontrado.", HttpStatus.NOT_FOUND));
    }

    public Contestant getContestantById(Long id) {
        return contestantRepository.findById(id)
            .orElseThrow(() -> new AppException("Concorrente não encontrado.", HttpStatus.NOT_FOUND));
    }

    //Create

    public Contest createContest(CreateContestDto dto) {
        Contest contest = new Contest();
        contest.setTitle(dto.title);
        contest.setDescription(dto.description);
        contest.setStartDateTime(dto.startDateTime);
        contest.setEndDateTime(dto.endDateTime);
        // prize stays null here: it is only set when the result is published
        return contestRepository.save(contest);
    }

    public Contestant createContestant(CreateContestantDto dto) {
        Contestant contestant = new Contestant();
        contestant.setName(dto.name);
        contestant.setProfession(dto.profession);
        contestant.setAge(dto.age);
        contestant.setStudies(dto.studies);
        contestant.setNotes(dto.notes);
        return contestantRepository.save(contestant);
    }

    public ContestContestant createContestContestant(CreateContestContestantDto dto) {
        Contest contest = this.contestRepository.findById(dto.contestId)
            .orElseThrow(() -> new AppException("Concurso não encontrado.", HttpStatus.NOT_FOUND));
        Contestant contestant = this.contestantRepository.findById(dto.contestantId)
            .orElseThrow(() -> new AppException("Concorrente não encontrado.", HttpStatus.NOT_FOUND));

        ContestContestantId id = new ContestContestantId(contest.getId(), contestant.getId());
        if (contestContestantRepository.existsById(id)) {
            throw new AppException("Esse concorrente já faz parte deste concurso.", HttpStatus.CONFLICT);
        }

        ContestContestant contestContestant = new ContestContestant(contest, contestant, dto.isSuperJoker);

        return this.contestContestantRepository.save(contestContestant);
    }


    //Delete

    @Transactional
    public void deleteContest(Long id) {
        Contest contest = contestRepository.findById(id)
            .orElseThrow(() -> new AppException("Concurso não encontrado.", HttpStatus.NOT_FOUND));

        // the join rows cascade with the contest; Contestant rows are kept —
        // they may be shared with other contests and are never deleted here
        voteRepository.deleteByContestId(id);
        contestRepository.delete(contest);
    }


    public void deleteContestant(Long id) {
        if (!contestantRepository.existsById(id)) {
            throw new AppException("Concorrente não encontrado.", HttpStatus.NOT_FOUND);
        }
        contestantRepository.deleteById(id);
    }

    public void deleteContestContestant(ContestContestantId id) {
        if (!contestContestantRepository.existsById(id)) {
            throw new AppException("Esse par concurso/concorrente não existe.", HttpStatus.NOT_FOUND);
        }
        contestContestantRepository.deleteById(id);
    }


    /**
     * Publishes the final result of a contest: the prize value the team won.
     * Once set, users can see whether their bet was right or wrong, and
     * further bets are closed. The result is write-once: publishing again
     * would silently flip everyone's Acertaste/Erraste with no audit trail.
     */
    public Contest setResult(Long contestId, Integer prize) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new AppException("Concurso não encontrado.", HttpStatus.NOT_FOUND));

        if (!PrizeLadder.isValid(prize)) {
            throw new AppException("Valor de prémio inválido.", HttpStatus.BAD_REQUEST);
        }

        if (contest.getPrize() != null) {
            throw new AppException("O resultado deste concurso já foi publicado.", HttpStatus.CONFLICT);
        }

        contest.setPrize(prize);
        return contestRepository.save(contest);
    }

    //Update

    public Contest updateContest(Long id, CreateContestDto dto) {
        Contest contest = contestRepository.findById(id)
                .orElseThrow(() -> new AppException("Concurso não encontrado.", HttpStatus.NOT_FOUND));

        contest.setTitle(dto.title);
        contest.setDescription(dto.description);
        contest.setStartDateTime(dto.startDateTime);
        contest.setEndDateTime(dto.endDateTime);

        return contestRepository.save(contest);
    }

    public Contestant updateContestant(Long id, CreateContestantDto dto) {
        Contestant contestant = contestantRepository.findById(id)
                .orElseThrow(() -> new AppException("Concorrente não encontrado.", HttpStatus.NOT_FOUND));

        contestant.setName(dto.name);
        contestant.setProfession(dto.profession);
        contestant.setAge(dto.age);
        contestant.setStudies(dto.studies);
        contestant.setNotes(dto.notes);

        return contestantRepository.save(contestant);
    }

    public ContestContestant updateContestContestant(ContestContestantId id, CreateContestContestantDto dto) {
        ContestContestant cc = contestContestantRepository.findById(id)
                .orElseThrow(() -> new AppException("Esse par concurso/concorrente não existe.", HttpStatus.NOT_FOUND));

        Contest contest = contestRepository.findById(dto.contestId)
                .orElseThrow(() -> new AppException("Concurso não encontrado.", HttpStatus.NOT_FOUND));
        cc.setContest(contest);

        Contestant contestant = contestantRepository.findById(dto.contestantId)
                .orElseThrow(() -> new AppException("Concorrente não encontrado.", HttpStatus.NOT_FOUND));
        cc.setContestant(contestant);

        cc.setIsSuperJoker(dto.isSuperJoker != null ? dto.isSuperJoker : cc.getIsSuperJoker());

        return contestContestantRepository.save(cc);
    }

}
