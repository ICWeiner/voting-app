package com.joker.apostas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

/**
 * A vote cast by a user on one contestant of one contest.
 *
 * <p>The (username, contest) pair is unique: each user may vote at most once
 * per contest. The aggregated tally is kept on {@link ContestContestant#getVoteCount()}.</p>
 */
@Entity
@Table(name = "vote", uniqueConstraints = {
        @UniqueConstraint(name = "uk_vote_username_contest", columnNames = {"username", "contestid"})
})
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false)
    private String username;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contestid", nullable = false)
    @JsonIgnore
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contestantid", nullable = false)
    @JsonIgnore
    private Contestant contestant;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    public Vote() {}

    public Vote(String username, Contest contest, Contestant contestant, LocalDate date) {
        this.username = username;
        this.contest = contest;
        this.contestant = contestant;
        this.date = date;
    }

    // Getters and setters
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public Contest getContest() { return contest; }
    public Contestant getContestant() { return contestant; }
    public LocalDate getDate() { return date; }

    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setContest(Contest contest) { this.contest = contest; }
    public void setContestant(Contestant contestant) { this.contestant = contestant; }
    public void setDate(LocalDate date) { this.date = date; }
}
