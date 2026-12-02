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
 * A user's bet on the final prize value that the contestants (a team) win
 * in one contest.
 *
 * <p>The (username, contest) pair is unique: each user may bet once per
 * contest, on one value of the {@link PrizeLadder}.</p>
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

    /** The prize value the user predicts the team will win. */
    @Column(name = "prize", nullable = false)
    private Integer prize;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    public Vote() {}

    public Vote(String username, Contest contest, Integer prize, LocalDate date) {
        this.username = username;
        this.contest = contest;
        this.prize = prize;
        this.date = date;
    }

    // Getters and setters
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public Contest getContest() { return contest; }
    public Integer getPrize() { return prize; }
    public LocalDate getDate() { return date; }

    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setContest(Contest contest) { this.contest = contest; }
    public void setPrize(Integer prize) { this.prize = prize; }
    public void setDate(LocalDate date) { this.date = date; }
}
