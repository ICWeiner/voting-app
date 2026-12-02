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

    /** The final prize value the team won. Must be on the prize ladder. */
    @NotNull
    private Integer prize;
}
