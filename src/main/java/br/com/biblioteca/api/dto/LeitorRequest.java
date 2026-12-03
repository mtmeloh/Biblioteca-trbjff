package br.com.biblioteca.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LeitorRequest(
        @NotNull Long pessoaId,
        @Size(max = 30) String telefone) {
}
