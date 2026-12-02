package com.joker.apostas.service;

import com.joker.apostas.dto.CreateContestContestantDto;
import com.joker.apostas.dto.CreateContestDto;
import com.joker.apostas.dto.CreateContestantDto;
import com.joker.apostas.exception.AppException;
import com.joker.apostas.model.Contest;
import com.joker.apostas.model.ContestContestant;
import com.joker.apostas.model.Contestant;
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
        contest.setPrize(dto.prize);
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

        voteRepository.deleteByContestId(id);

        contest.getContestContestants().forEach(cc -> {
            Contestant contestant = cc.getContestant();
            contestContestantRepository.delete(cc);
            contestantRepository.delete(contestant);
        });

        contestRepository.delete(contest);
    }


    public void deleteContestant(Long id) {
        if (!contestantRepository.existsById(id)) {
            throw new AppException("Concorrente não encontrado.", HttpStatus.NOT_FOUND);
        }
        voteRepository.deleteByContestantId(id);
        contestantRepository.deleteById(id);
    }

    public void deleteContestContestant(ContestContestantId id) {
        if (!contestContestantRepository.existsById(id)) {
            throw new AppException("Esse par concurso/concorrente não existe.", HttpStatus.NOT_FOUND);
        }
        voteRepository.deleteByContestIdAndContestantId(id.getContestId(), id.getContestantId());
        contestContestantRepository.deleteById(id);
    }


    /**
     * Publishes the final result of a contest: which contestant won.
     * Once set, users can see whether their vote was right or wrong.
     */
    public Contest setResult(Long contestId, Long contestantId) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new AppException("Concurso não encontrado.", HttpStatus.NOT_FOUND));

        if (!contestContestantRepository.existsById(new ContestContestantId(contestId, contestantId))) {
            throw new AppException("Esse concorrente não faz parte deste concurso.", HttpStatus.NOT_FOUND);
        }

        contest.setWinnerContestantId(contestantId);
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
        contest.setPrize(dto.prize);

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
