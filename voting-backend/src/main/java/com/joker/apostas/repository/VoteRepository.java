package com.joker.apostas.repository;

import com.joker.apostas.model.Vote;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {

    /** A user may cast at most one bet per contest. */
    Optional<Vote> findByUsernameAndContestId(String username, Long contestId);

    @Modifying
    @Query("DELETE FROM Vote v WHERE v.contest.id = :contestId")
    void deleteByContestId(@Param("contestId") Long contestId);
}
