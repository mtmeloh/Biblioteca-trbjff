package br.com.biblioteca.api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record EmprestimoRequest(
        @NotNull Long leitorId,
        @NotNull Long bibliotecarioId,
        @NotNull @Future LocalDate dataPrevistaDevolucao,
        @NotEmpty @Size(max = 20) List<@NotNull Long> exemplarIds) {
}
