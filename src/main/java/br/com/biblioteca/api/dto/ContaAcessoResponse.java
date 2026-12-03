package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.PerfilAcesso;
import br.com.biblioteca.domain.StatusContaAcesso;

import java.util.List;

public record ContaAcessoResponse(
        Long id,
        Long pessoaId,
        String pessoaNome,
        String login,
        StatusContaAcesso status,
        List<PerfilAcesso> perfis) {
}
