package br.com.biblioteca.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record LivroRequest(

        @NotBlank(message = "Código de barras é obrigatório")
        @Size(max = 50)
        String codigoBarras,

        @NotBlank(message = "Descrição é obrigatória")
        @Size(max = 150)
        String descricao,

        @NotNull(message = "Saldo de estoque é obrigatório")
        @Digits(integer = 6, fraction = 0, message = "Saldo deve ser um número inteiro")
        @DecimalMin(value = "0.0", inclusive = true,
                message = "Saldo de estoque não pode ser negativo")
        @DecimalMax(value = "500.0", message = "Cadastre no máximo 500 exemplares por operação")
        BigDecimal saldoEstoque,

        @NotNull(message = "Valor unitário é obrigatório")
        @DecimalMin(value = "0.0", inclusive = true,
                message = "Valor unitário não pode ser negativo")
        BigDecimal valorUnitario,

        @NotNull(message = "Estoque mínimo é obrigatório")
        @Digits(integer = 6, fraction = 0, message = "Estoque mínimo deve ser um número inteiro")
        @DecimalMin(value = "0.0", inclusive = true,
                message = "Estoque mínimo não pode ser negativo")
        @DecimalMax(value = "100000.0")
        BigDecimal estoqueMinimo,

        @NotNull(message = "Categoria é obrigatória")
        Long categoriaId,

        Long editoraId

) {
}
