package com.joker.apostas.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CredentialsDto {

    @NotEmpty
    @Size(max = 254, message = "Identificador demasiado longo.")
    private String identifier;

    @NotEmpty
    private char[] password;

}
