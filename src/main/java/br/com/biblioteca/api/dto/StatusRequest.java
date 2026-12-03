package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.Status;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull Status status) {
}
