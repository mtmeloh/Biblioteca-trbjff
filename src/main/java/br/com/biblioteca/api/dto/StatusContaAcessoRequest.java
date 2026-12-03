package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.StatusContaAcesso;
import jakarta.validation.constraints.NotNull;

public record StatusContaAcessoRequest(@NotNull StatusContaAcesso status) {
}
