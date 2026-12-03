package br.com.biblioteca.api.mapper;

import br.com.biblioteca.api.dto.BibliotecarioResponse;
import br.com.biblioteca.domain.Bibliotecario;

public final class BibliotecarioMapper {

    private BibliotecarioMapper() {
    }

    public static BibliotecarioResponse toResponse(Bibliotecario bibliotecario) {
        var pessoa = bibliotecario.getPessoa();
        return new BibliotecarioResponse(
                bibliotecario.getId(),
                pessoa.getId(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                bibliotecario.getMatricula(),
                bibliotecario.getFuncao(),
                bibliotecario.getDataAdmissao());
    }
}
