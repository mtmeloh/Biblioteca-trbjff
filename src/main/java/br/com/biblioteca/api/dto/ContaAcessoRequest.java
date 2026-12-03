package br.com.biblioteca.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContaAcessoRequest(
        @NotNull Long pessoaId,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,80}") String login,
        @NotBlank @Size(min = 12, max = 72,
                message = "Senha deve ter entre 12 e 72 caracteres") String senha) {
}
