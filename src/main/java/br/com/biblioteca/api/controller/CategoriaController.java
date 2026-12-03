package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.Paginacao;
import br.com.biblioteca.api.dto.*;
import br.com.biblioteca.api.mapper.CategoriaMapper;
import br.com.biblioteca.application.CategoriaService;
import br.com.biblioteca.domain.Status;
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
@RequestMapping("/api/categorias")
@Tag(name = "Categorias")
@SecurityRequirement(name = "bearerAuth")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Cadastra uma categoria")
    public ResponseEntity<CategoriaResponse> cadastrar(
            @Valid @RequestBody CategoriaRequest request) {
        var categoria = service.cadastrar(request.nome());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CategoriaMapper.toResponse(categoria));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta uma categoria")
    public CategoriaResponse buscarPorId(@PathVariable Long id) {
        return CategoriaMapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    @Operation(summary = "Pesquisa categorias com filtros e paginação")
    public PaginaResponse<CategoriaResponse> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "nome,asc") String sort) {
        Pageable pageable = Paginacao.criar(page, size, sort, "nome",
                Set.of("id", "nome", "status"));
        return PaginaResponse.de(service.listar(nome, status, pageable)
                .map(CategoriaMapper::toResponse));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Substitui os dados editáveis de uma categoria")
    public CategoriaResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequest request) {
        return CategoriaMapper.toResponse(service.atualizar(id, request.nome()));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Ativa ou inativa uma categoria")
    public CategoriaResponse atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return CategoriaMapper.toResponse(service.atualizarStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma categoria sem livros associados")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
