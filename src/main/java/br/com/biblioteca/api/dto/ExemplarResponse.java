package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.StatusExemplar;

public record ExemplarResponse(
        Long id,
        String codigoAcervo,
        StatusExemplar status,
        Long livroId,
        String livroDescricao) {
}
