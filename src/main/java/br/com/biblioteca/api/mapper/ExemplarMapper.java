package br.com.biblioteca.api.mapper;

import br.com.biblioteca.api.dto.ExemplarResponse;
import br.com.biblioteca.domain.Exemplar;

public final class ExemplarMapper {

    private ExemplarMapper() {
    }

    public static ExemplarResponse toResponse(Exemplar exemplar) {
        return new ExemplarResponse(
                exemplar.getId(),
                exemplar.getCodigoAcervo(),
                exemplar.getStatus(),
                exemplar.getLivro().getId(),
                exemplar.getLivro().getDescricao());
    }
}
