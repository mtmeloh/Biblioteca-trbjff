package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.Status;

import java.time.LocalDate;

public record PessoaResponse(
        Long id,
        String nome,
        String email,
        String cpf,
        LocalDate dataCadastro,
        Status status) {
}
