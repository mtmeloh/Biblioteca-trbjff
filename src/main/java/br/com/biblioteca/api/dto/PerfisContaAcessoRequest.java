package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.PerfilAcesso;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record PerfisContaAcessoRequest(@NotEmpty Set<PerfilAcesso> perfis) {
}
