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
public class SetResultDto {

    /** The contestant that won the contest. */
    @NotNull
    private Long contestantId;
}
