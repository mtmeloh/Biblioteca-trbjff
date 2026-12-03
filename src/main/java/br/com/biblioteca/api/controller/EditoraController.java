package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.Paginacao;
import br.com.biblioteca.api.dto.EditoraRequest;
import br.com.biblioteca.api.dto.EditoraResponse;
import br.com.biblioteca.api.dto.PaginaResponse;
import br.com.biblioteca.api.dto.StatusRequest;
import br.com.biblioteca.api.mapper.EditoraMapper;
import br.com.biblioteca.application.EditoraService;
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
@RequestMapping("/api/editoras")
@Tag(name = "Editoras")
@SecurityRequirement(name = "bearerAuth")
public class EditoraController {

    private final EditoraService service;

    public EditoraController(EditoraService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Cadastra uma editora")
    public ResponseEntity<EditoraResponse> cadastrar(@Valid @RequestBody EditoraRequest request) {
        var editora = service.cadastrar(request.razaoSocial(), request.cnpj());
        return ResponseEntity.status(HttpStatus.CREATED).body(EditoraMapper.toResponse(editora));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta uma editora")
    public EditoraResponse buscarPorId(@PathVariable Long id) {
        return EditoraMapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    @Operation(summary = "Pesquisa editoras com filtros e paginação")
    public PaginaResponse<EditoraResponse> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "razaoSocial,asc") String sort) {
        Pageable pageable = Paginacao.criar(page, size, sort, "razaoSocial",
                Set.of("id", "razaoSocial", "cnpj", "status"));
        return PaginaResponse.de(service.listar(nome, status, pageable)
                .map(EditoraMapper::toResponse));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Substitui os dados editáveis de uma editora")
    public EditoraResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EditoraRequest request) {
        return EditoraMapper.toResponse(
                service.atualizar(id, request.razaoSocial(), request.cnpj()));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Ativa ou inativa uma editora")
    public EditoraResponse atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return EditoraMapper.toResponse(service.atualizarStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma editora sem livros associados")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
