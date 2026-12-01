package com.joker.apostas.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVoteDto {

    @NotNull
    private Long contestId;

    @NotNull
    private Long contestantId;
}
