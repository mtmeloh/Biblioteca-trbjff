package br.com.biblioteca.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EditoraRequest(

        @NotBlank(message = "Razão social é obrigatória")
        @Size(max = 150)
        String razaoSocial,

        @NotBlank(message = "CNPJ é obrigatório")
        @Pattern(
                regexp = "\\d{14}",
                message = "CNPJ deve possuir 14 dígitos"
        )
        String cnpj

) {
}
