package br.com.biblioteca.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(

        @NotBlank(message = "Nome da categoria é obrigatório")
        @Size(max = 120)
        String nome

) {
}
