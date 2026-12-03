package br.com.biblioteca.api.mapper;

import br.com.biblioteca.api.dto.PessoaResponse;
import br.com.biblioteca.domain.Pessoa;

public final class PessoaMapper {

    private PessoaMapper() {
    }

    public static PessoaResponse toResponse(Pessoa pessoa) {
        return new PessoaResponse(
                pessoa.getId(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                pessoa.getDataCadastro(),
                pessoa.getStatus());
    }
}
