package com.joker.apostas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignUpDto {

    @NotEmpty
    @Pattern(regexp = "^[a-zA-Z0-9_.-]{3,32}$",
            message = "O nome de utilizador deve ter 3-32 caracteres (letras, números, . _ -).")
    private String username;

    @NotEmpty
    @Email(message = "Email inválido.")
    private String email;

    @NotEmpty
    @Size(min = 8, max = 128, message = "A password deve ter pelo menos 8 caracteres.")
    private char[] password;

}
