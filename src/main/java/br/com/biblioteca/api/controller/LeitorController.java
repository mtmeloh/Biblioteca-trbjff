package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.Paginacao;
import br.com.biblioteca.api.dto.LeitorRequest;
import br.com.biblioteca.api.dto.LeitorTelefoneRequest;
import br.com.biblioteca.api.dto.LeitorResponse;
import br.com.biblioteca.api.dto.PaginaResponse;
import br.com.biblioteca.api.mapper.LeitorMapper;
import br.com.biblioteca.application.LeitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/leitores")
@Tag(name = "Leitores")
@SecurityRequirement(name = "bearerAuth")
public class LeitorController {

    private final LeitorService service;

    public LeitorController(LeitorService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Atribui o papel de leitor a uma pessoa")
    public ResponseEntity<LeitorResponse> cadastrar(@Valid @RequestBody LeitorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(LeitorMapper.toResponse(service.cadastrar(request.pessoaId(), request.telefone())));
    }

    @GetMapping("/{id}")
    public LeitorResponse buscar(@PathVariable Long id) {
        return LeitorMapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public PaginaResponse<LeitorResponse> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,asc") String sort) {
        Pageable pageable = Paginacao.criar(page, size, sort, "id", Set.of("id"));
        return PaginaResponse.de(service.listar(pageable).map(LeitorMapper::toResponse));
    }

    @PutMapping("/{id}")
    public LeitorResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody LeitorTelefoneRequest request) {
        var leitor = service.atualizarTelefone(id, request.telefone());
        return LeitorMapper.toResponse(leitor);
    }
}
