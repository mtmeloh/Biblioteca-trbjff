package br.com.biblioteca.api.dto;

import br.com.biblioteca.domain.StatusEmprestimo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record EmprestimoResponse(
        Long id,
        Long leitorId,
        String leitorNome,
        Long bibliotecarioId,
        String bibliotecarioNome,
        LocalDateTime dataEmprestimo,
        StatusEmprestimo status,
        BigDecimal multaAtual,
        List<ItemEmprestimoResponse> itens) {
}
