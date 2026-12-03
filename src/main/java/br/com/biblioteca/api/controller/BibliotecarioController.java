package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.Paginacao;
import br.com.biblioteca.api.dto.BibliotecarioRequest;
import br.com.biblioteca.api.dto.BibliotecarioAtualizacaoRequest;
import br.com.biblioteca.api.dto.BibliotecarioResponse;
import br.com.biblioteca.api.dto.PaginaResponse;
import br.com.biblioteca.api.mapper.BibliotecarioMapper;
import br.com.biblioteca.application.BibliotecarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Set;

@RestController
@RequestMapping("/api/bibliotecarios")
@Tag(name = "Bibliotecários")
@SecurityRequirement(name = "bearerAuth")
public class BibliotecarioController {

    private final BibliotecarioService service;

    public BibliotecarioController(BibliotecarioService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Atribui a uma pessoa o papel de bibliotecário")
    public ResponseEntity<BibliotecarioResponse> cadastrar(
            @Valid @RequestBody BibliotecarioRequest request) {
        var bibliotecario = service.cadastrar(
                request.pessoaId(),
                request.matricula(),
                request.funcao(),
                request.dataAdmissao());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BibliotecarioMapper.toResponse(bibliotecario));
    }

    @GetMapping("/{id}")
    public BibliotecarioResponse buscar(@PathVariable Long id) {
        return BibliotecarioMapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public PaginaResponse<BibliotecarioResponse> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,asc") String sort) {
        Pageable pageable = Paginacao.criar(page, size, sort, "id", Set.of("id"));
        return PaginaResponse.de(service.listar(pageable).map(BibliotecarioMapper::toResponse));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public BibliotecarioResponse atualizar(
            @PathVariable Long id,
            @RequestBody @Valid BibliotecarioAtualizacaoRequest request) {
        return BibliotecarioMapper.toResponse(
                service.atualizar(id, request.matricula(), request.funcao()));
    }
}
