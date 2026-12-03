package br.com.biblioteca.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record LivroAtualizacaoRequest(
        @NotBlank @Size(max = 150) String descricao,
        @NotNull @DecimalMin("0.0") @Digits(integer = 16, fraction = 2) BigDecimal valorUnitario,
        @NotNull @DecimalMin("0.0") @Digits(integer = 6, fraction = 0) BigDecimal estoqueMinimo,
        @NotNull Long categoriaId,
        Long editoraId) {
}
