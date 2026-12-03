package br.com.biblioteca.api.mapper;

import br.com.biblioteca.api.dto.ContaAcessoResponse;
import br.com.biblioteca.domain.ContaAcesso;

public final class ContaAcessoMapper {

    private ContaAcessoMapper() {
    }

    public static ContaAcessoResponse toResponse(ContaAcesso conta) {
        return new ContaAcessoResponse(
                conta.getId(),
                conta.getPessoa().getId(),
                conta.getPessoa().getNome(),
                conta.getLogin(),
                conta.getStatus(),
                conta.getPerfis().stream().sorted().toList());
    }
}
