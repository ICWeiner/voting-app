package com.joker.apostas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoteDto {

    private Long id;
    private Long contestId;
    private Long contestantId;
    private LocalDate date;
}
