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

    /** A value from the prize ladder (0, 200, 500, 1000, 3000, 10000, 50000). */
    @NotNull
    private Integer prize;
}
