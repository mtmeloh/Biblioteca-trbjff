package br.com.biblioteca.api.mapper;

import br.com.biblioteca.api.dto.LeitorResponse;
import br.com.biblioteca.domain.Leitor;

public final class LeitorMapper {

    private LeitorMapper() {
    }

    public static LeitorResponse toResponse(Leitor leitor) {
        var pessoa = leitor.getPessoa();
        return new LeitorResponse(
                leitor.getId(),
                pessoa.getId(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                pessoa.getStatus(),
                leitor.getTelefone());
    }
}
