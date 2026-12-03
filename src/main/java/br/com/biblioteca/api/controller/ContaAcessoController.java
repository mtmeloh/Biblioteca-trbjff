package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.Paginacao;
import br.com.biblioteca.api.dto.*;
import br.com.biblioteca.api.mapper.ContaAcessoMapper;
import br.com.biblioteca.application.ContaAcessoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/contas")
@Tag(name = "Contas de acesso")
@SecurityRequirement(name = "bearerAuth")
public class ContaAcessoController {

    private final ContaAcessoService service;

    public ContaAcessoController(ContaAcessoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Cria uma conta de operador para uma pessoa existente")
    public ResponseEntity<ContaAcessoResponse> criar(@Valid @RequestBody ContaAcessoRequest request) {
        var conta = service.criar(request.pessoaId(), request.login(), request.senha());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ContaAcessoMapper.toResponse(conta));
    }

    @GetMapping
    @Operation(summary = "Lista contas de acesso")
    public PaginaResponse<ContaAcessoResponse> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,asc") String sort) {
        Pageable pageable = Paginacao.criar(page, size, sort, "id", Set.of("id", "login", "status"));
        return PaginaResponse.de(service.listar(pageable).map(ContaAcessoMapper::toResponse));
    }

    @GetMapping("/{id}")
    public ContaAcessoResponse buscar(@PathVariable Long id) {
        return ContaAcessoMapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping("/minha")
    @Operation(summary = "Consulta a conta associada ao token autenticado")
    public ContaAcessoResponse minhaConta(Authentication authentication) {
        return ContaAcessoMapper.toResponse(service.buscarMinhaConta(authentication.getName()));
    }

    @PutMapping("/minha/senha")
    @Operation(summary = "Altera a própria senha após validar a senha atual")
    public ResponseEntity<Void> alterarMinhaSenha(
            Authentication authentication,
            @Valid @RequestBody AlterarSenhaRequest request) {
        service.alterarMinhaSenha(
                authentication.getName(),
                request.senhaAtual(),
                request.novaSenha());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/perfis")
    @Operation(summary = "Substitui perfis de acesso; administrador também recebe operador")
    public ContaAcessoResponse atualizarPerfis(
            @PathVariable Long id,
            @Valid @RequestBody PerfisContaAcessoRequest request) {
        return ContaAcessoMapper.toResponse(service.atualizarPerfis(id, request.perfis()));
    }

    @PutMapping("/{id}/status")
    public ContaAcessoResponse atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusContaAcessoRequest request) {
        return ContaAcessoMapper.toResponse(service.atualizarStatus(id, request.status()));
    }
}
