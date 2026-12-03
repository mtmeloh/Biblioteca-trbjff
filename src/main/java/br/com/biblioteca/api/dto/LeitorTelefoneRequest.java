package br.com.biblioteca.api.dto;

import jakarta.validation.constraints.Size;

public record LeitorTelefoneRequest(@Size(max = 30) String telefone) {
}
