package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.StatusItemEmprestimo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ItemEmprestimoResponse(
        Long id,
        Long exemplarId,
        String codigoAcervo,
        Long livroId,
        String livroDescricao,
        LocalDate dataPrevistaDevolucao,
        BigDecimal multaDiaria,
        LocalDate dataDevolucao,
        StatusItemEmprestimo status,
        long diasAtraso,
        BigDecimal multaCalculada) {
}
