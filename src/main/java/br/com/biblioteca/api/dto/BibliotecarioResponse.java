package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.FuncaoBibliotecario;

import java.time.LocalDate;

public record BibliotecarioResponse(
        Long id,
        Long pessoaId,
        String nome,
        String email,
        String cpf,
        String matricula,
        FuncaoBibliotecario funcao,
        LocalDate dataAdmissao) {
}
