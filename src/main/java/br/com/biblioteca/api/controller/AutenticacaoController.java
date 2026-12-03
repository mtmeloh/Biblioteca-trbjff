package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.dto.LoginRequest;
import br.com.biblioteca.api.dto.TokenResponse;
import br.com.biblioteca.application.AutenticacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/autenticacao")
@Tag(name = "Autenticação")
public class AutenticacaoController {

    private final AutenticacaoService service;

    public AutenticacaoController(AutenticacaoService service) {
        this.service = service;
    }

    @PostMapping("/login")
    @Operation(summary = "Autentica login e senha e retorna um JWT Bearer")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return service.autenticar(request.login(), request.senha());
    }
}
