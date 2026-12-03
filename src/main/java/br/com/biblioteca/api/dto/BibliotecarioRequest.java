package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.FuncaoBibliotecario;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record BibliotecarioRequest(
        @NotNull Long pessoaId,
        @NotNull @Size(min = 2, max = 30) String matricula,
        @NotNull FuncaoBibliotecario funcao,
        @NotNull LocalDate dataAdmissao) {
}
