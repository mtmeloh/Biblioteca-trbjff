package br.com.biblioteca.api.mapper;

import br.com.biblioteca.api.dto.EmprestimoResponse;
import br.com.biblioteca.api.dto.ItemEmprestimoResponse;
import br.com.biblioteca.domain.Emprestimo;
import br.com.biblioteca.domain.ItemEmprestimo;

import java.time.LocalDate;

public final class EmprestimoMapper {

    private EmprestimoMapper() {
    }

    public static EmprestimoResponse toResponse(Emprestimo emprestimo, LocalDate hoje) {
        var leitor = emprestimo.getLeitor();
        var bibliotecario = emprestimo.getBibliotecario();
        return new EmprestimoResponse(
                emprestimo.getId(),
                leitor.getId(),
                leitor.getPessoa().getNome(),
                bibliotecario.getId(),
                bibliotecario.getPessoa().getNome(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getStatus(),
                emprestimo.calcularMulta(hoje),
                emprestimo.getItens().stream()
                        .map(item -> toItemResponse(item, hoje))
                        .toList());
    }

    private static ItemEmprestimoResponse toItemResponse(ItemEmprestimo item, LocalDate hoje) {
        var exemplar = item.getExemplar();
        var livro = exemplar.getLivro();
        return new ItemEmprestimoResponse(
                item.getId(),
                exemplar.getId(),
                exemplar.getCodigoAcervo(),
                livro.getId(),
                livro.getDescricao(),
                item.getDataPrevistaDevolucao(),
                item.getMultaDiaria(),
                item.getDataDevolucao(),
                item.getStatus(),
                item.diasAtraso(hoje),
                item.calcularMulta(hoje));
    }
}
