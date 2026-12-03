package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.Paginacao;
import br.com.biblioteca.api.dto.EmprestimoRequest;
import br.com.biblioteca.api.dto.EmprestimoResponse;
import br.com.biblioteca.api.dto.PaginaResponse;
import br.com.biblioteca.api.mapper.EmprestimoMapper;
import br.com.biblioteca.application.EmprestimoService;
import br.com.biblioteca.domain.StatusEmprestimo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;

@RestController
@RequestMapping("/api/emprestimos")
@Tag(name = "Empréstimos")
@SecurityRequirement(name = "bearerAuth")
public class EmprestimoController {

    private final EmprestimoService service;
    private final Clock clock;

    public EmprestimoController(EmprestimoService service, Clock clock) {
        this.service = service;
        this.clock = clock;
    }

    @PostMapping
    @Operation(summary = "Registra empréstimo e reserva exemplares em uma transação")
    public ResponseEntity<EmprestimoResponse> criar(
            @Valid @RequestBody EmprestimoRequest request) {
        var emprestimo = service.criar(
                request.leitorId(),
                request.bibliotecarioId(),
                request.dataPrevistaDevolucao(),
                request.exemplarIds());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(EmprestimoMapper.toResponse(emprestimo, LocalDate.now(clock)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta empréstimo, itens e multa calculada")
    public EmprestimoResponse buscar(@PathVariable Long id) {
        return EmprestimoMapper.toResponse(service.buscarPorId(id), LocalDate.now(clock));
    }

    @GetMapping
    @Operation(summary = "Pesquisa empréstimos por leitor, estado e período")
    public PaginaResponse<EmprestimoResponse> listar(
            @RequestParam(required = false) Long leitorId,
            @RequestParam(required = false) StatusEmprestimo status,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dataEmprestimo,desc") String sort) {
        Pageable pageable = Paginacao.criar(page, size, sort, "dataEmprestimo",
                Set.of("id", "dataEmprestimo", "status"));
        LocalDate hoje = LocalDate.now(clock);
        return PaginaResponse.de(service.listar(leitorId, status, inicio, fim, pageable)
                .map(emprestimo -> EmprestimoMapper.toResponse(emprestimo, hoje)));
    }

    @PostMapping("/{id}/itens/{itemId}/devolucoes")
    @Operation(summary = "Registra a devolução de um exemplar")
    public EmprestimoResponse devolver(
            @PathVariable Long id,
            @PathVariable Long itemId) {
        return EmprestimoMapper.toResponse(
                service.devolverItem(id, itemId),
                LocalDate.now(clock));
    }

    @PostMapping("/{id}/cancelamentos")
    @Operation(summary = "Cancela empréstimo antes de qualquer devolução")
    public EmprestimoResponse cancelar(@PathVariable Long id) {
        return EmprestimoMapper.toResponse(
                service.cancelar(id),
                LocalDate.now(clock));
    }
}
