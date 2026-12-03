package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.Status;

public record LeitorResponse(
        Long id,
        Long pessoaId,
        String nome,
        String email,
        String cpf,
        Status status,
        String telefone) {
}
