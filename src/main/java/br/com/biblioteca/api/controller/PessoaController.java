package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.Paginacao;
import br.com.biblioteca.api.dto.PaginaResponse;
import br.com.biblioteca.api.dto.PessoaRequest;
import br.com.biblioteca.api.dto.PessoaResponse;
import br.com.biblioteca.api.dto.StatusRequest;
import br.com.biblioteca.api.mapper.PessoaMapper;
import br.com.biblioteca.application.PessoaService;
import br.com.biblioteca.domain.Status;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/pessoas")
@Tag(name = "Pessoas")
@SecurityRequirement(name = "bearerAuth")
public class PessoaController {

    private final PessoaService service;

    public PessoaController(PessoaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Cadastra a identidade civil de uma pessoa")
    public org.springframework.http.ResponseEntity<PessoaResponse> cadastrar(
            @Valid @RequestBody PessoaRequest request) {
        var pessoa = service.cadastrar(request.nome(), request.email(), request.cpf());
        return org.springframework.http.ResponseEntity
                .status(org.springframework.http.HttpStatus.CREATED)
                .body(PessoaMapper.toResponse(pessoa));
    }

    @GetMapping("/{id}")
    public PessoaResponse buscar(@PathVariable Long id) {
        return PessoaMapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    @Operation(summary = "Pesquisa pessoas por nome, e-mail, CPF e status")
    public PaginaResponse<PessoaResponse> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "nome,asc") String sort) {
        Pageable pageable = Paginacao.criar(page, size, sort, "nome",
                Set.of("id", "nome", "email", "cpf", "dataCadastro", "status"));
        return PaginaResponse.de(service.listar(busca, status, pageable)
                .map(PessoaMapper::toResponse));
    }

    @PutMapping("/{id}")
    public PessoaResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PessoaRequest request) {
        return PessoaMapper.toResponse(
                service.atualizar(id, request.nome(), request.email(), request.cpf()));
    }

    @PutMapping("/{id}/status")
    public PessoaResponse atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return PessoaMapper.toResponse(service.atualizarStatus(id, request.status()));
    }
}
