package br.com.biblioteca.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MovimentacaoEstoqueRequest(
        @NotNull
        @Min(value = 1, message = "Quantidade deve ser maior que zero")
        @Max(value = 500, message = "Uma movimentação pode criar ou retirar até 500 exemplares")
        Integer quantidade) {
}
