package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.Paginacao;
import br.com.biblioteca.api.dto.*;
import br.com.biblioteca.api.mapper.ExemplarMapper;
import br.com.biblioteca.api.mapper.LivroMapper;
import br.com.biblioteca.application.LivroService;
import br.com.biblioteca.domain.Livro;
import br.com.biblioteca.domain.Status;
import br.com.biblioteca.domain.StatusExemplar;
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
@RequestMapping("/api/livros")
@Tag(name = "Livros e acervo")
@SecurityRequirement(name = "bearerAuth")
public class LivroController {

    private final LivroService service;
    private final Clock clock;

    public LivroController(LivroService service, Clock clock) {
        this.service = service;
        this.clock = clock;
    }

    @PostMapping
    @Operation(summary = "Cadastra um livro e seus exemplares iniciais")
    public ResponseEntity<LivroResponse> cadastrar(@Valid @RequestBody LivroRequest request) {
        Livro livro = new Livro(
                request.codigoBarras(),
                request.descricao(),
                request.saldoEstoque(),
                request.valorUnitario(),
                request.estoqueMinimo(),
                LocalDate.now(clock));
        Livro salvo = service.cadastrar(livro, request.categoriaId(), request.editoraId());
        return ResponseEntity.status(HttpStatus.CREATED).body(LivroMapper.toResponse(salvo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um livro")
    public LivroResponse buscarPorId(@PathVariable Long id) {
        return LivroMapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    @Operation(summary = "Pesquisa livros por texto, categoria, editora, status e disponibilidade")
    public PaginaResponse<LivroResponse> listar(
            @RequestParam(required = false, name = "busca") String texto,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long editoraId,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Boolean disponivel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "descricao,asc") String sort) {
        Pageable pageable = Paginacao.criar(page, size, sort, "descricao",
                Set.of("id", "descricao", "codigoBarras", "valorUnitario", "dataCadastro", "status"));
        return PaginaResponse.de(service.listar(
                        texto, categoriaId, editoraId, status, disponivel, pageable)
                .map(LivroMapper::toResponse));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Substitui dados editáveis sem alterar código, estoque ou status")
    public LivroResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody LivroAtualizacaoRequest request) {
        return LivroMapper.toResponse(service.atualizar(
                id,
                request.descricao(),
                request.valorUnitario(),
                request.estoqueMinimo(),
                request.categoriaId(),
                request.editoraId()));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Ativa ou inativa um livro")
    public LivroResponse atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return LivroMapper.toResponse(service.atualizarStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui livro que nunca teve exemplares no acervo")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/estoque/entradas")
    @Operation(summary = "Adiciona novos exemplares disponíveis ao acervo")
    public ResponseEntity<java.util.List<ExemplarResponse>> receberEstoque(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        var exemplares = service.receberEstoque(id, request.quantidade())
                .stream().map(ExemplarMapper::toResponse).toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(exemplares);
    }

    @PostMapping("/{id}/estoque/saidas")
    @Operation(summary = "Retira exemplares disponíveis sem apagar seu histórico")
    public java.util.List<ExemplarResponse> retirarEstoque(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return service.retirarEstoque(id, request.quantidade())
                .stream().map(ExemplarMapper::toResponse).toList();
    }

    @GetMapping("/{id}/exemplares")
    @Operation(summary = "Lista exemplares e seus estados de circulação")
    public java.util.List<ExemplarResponse> listarExemplares(
            @PathVariable Long id,
            @RequestParam(required = false) StatusExemplar status) {
        var exemplares = service.listarExemplares(id);
        return exemplares.stream()
                .filter(exemplar -> status == null || exemplar.getStatus() == status)
                .map(ExemplarMapper::toResponse)
                .toList();
    }
}
