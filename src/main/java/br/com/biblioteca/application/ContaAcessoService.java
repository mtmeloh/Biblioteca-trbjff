package br.com.biblioteca.application;

import br.com.biblioteca.domain.*;
import br.com.biblioteca.exception.CredenciaisInvalidasException;
import br.com.biblioteca.exception.RecursoDuplicadoException;
import br.com.biblioteca.exception.RecursoNaoEncontradoException;
import br.com.biblioteca.repository.ContaAcessoRepository;
import br.com.biblioteca.repository.PessoaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;

@Service
public class ContaAcessoService {

    private final ContaAcessoRepository contaRepository;
    private final PessoaRepository pessoaRepository;
    private final PasswordEncoder passwordEncoder;

    public ContaAcessoService(
            ContaAcessoRepository contaRepository,
            PessoaRepository pessoaRepository,
            PasswordEncoder passwordEncoder) {
        this.contaRepository = contaRepository;
        this.pessoaRepository = pessoaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ContaAcesso criar(Long pessoaId, String login, String senha) {
        Pessoa pessoa = pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa não encontrada"));
        if (pessoa.getStatus() != Status.ATIVO) {
            throw new IllegalArgumentException("Pessoa inativa não pode receber conta de acesso");
        }
        if (contaRepository.existsByLoginIgnoreCase(login)) {
            throw new RecursoDuplicadoException("Login já cadastrado");
        }
        if (contaRepository.existsByPessoaId(pessoaId)) {
            throw new RecursoDuplicadoException("Pessoa já possui conta de acesso");
        }
        return contaRepository.save(new ContaAcesso(
                pessoa,
                login,
                passwordEncoder.encode(senha)));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Page<ContaAcesso> listar(Pageable pageable) {
        return contaRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ContaAcesso buscarPorId(Long id) {
        return porId(id);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('OPERADOR', 'ADMINISTRADOR')")
    public ContaAcesso buscarMinhaConta(String login) {
        return contaRepository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta de acesso não encontrada"));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('OPERADOR', 'ADMINISTRADOR')")
    public void alterarMinhaSenha(String login, String senhaAtual, String novaSenha) {
        ContaAcesso conta = contaRepository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta de acesso não encontrada"));
        if (conta.getStatus() != StatusContaAcesso.ATIVA
                || !passwordEncoder.matches(senhaAtual, conta.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }
        conta.alterarSenha(passwordEncoder.encode(novaSenha));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ContaAcesso atualizarPerfis(Long id, Set<PerfilAcesso> novosPerfis) {
        ContaAcesso conta = bloquear(id);
        Set<PerfilAcesso> perfis = novosPerfis == null || novosPerfis.isEmpty()
                ? EnumSet.noneOf(PerfilAcesso.class)
                : EnumSet.copyOf(novosPerfis);
        if (perfis.contains(PerfilAcesso.ADMINISTRADOR)) {
            perfis.add(PerfilAcesso.OPERADOR);
        }
        if (perfis.isEmpty()) {
            throw new IllegalArgumentException("A conta precisa ter ao menos um perfil");
        }
        boolean removendoUltimoAdministrador =
                conta.getStatus() == StatusContaAcesso.ATIVA
                        && conta.getPerfis().contains(PerfilAcesso.ADMINISTRADOR)
                        && !perfis.contains(PerfilAcesso.ADMINISTRADOR)
                        && contaRepository.contarAtivasComPerfil(
                        StatusContaAcesso.ATIVA,
                        PerfilAcesso.ADMINISTRADOR) <= 1;
        if (removendoUltimoAdministrador) {
            throw new IllegalStateException("Não é permitido remover o último administrador ativo");
        }
        conta.substituirPerfis(perfis);
        return carregar(id);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ContaAcesso atualizarStatus(Long id, StatusContaAcesso status) {
        ContaAcesso conta = bloquear(id);
        boolean bloqueandoUltimoAdministrador =
                status == StatusContaAcesso.BLOQUEADA
                        && conta.getStatus() == StatusContaAcesso.ATIVA
                        && conta.getPerfis().contains(PerfilAcesso.ADMINISTRADOR)
                        && contaRepository.contarAtivasComPerfil(
                        StatusContaAcesso.ATIVA,
                        PerfilAcesso.ADMINISTRADOR) <= 1;
        if (bloqueandoUltimoAdministrador) {
            throw new IllegalStateException("Não é permitido bloquear o último administrador ativo");
        }
        if (status == StatusContaAcesso.ATIVA) {
            if (conta.getPessoa().getStatus() != Status.ATIVO) {
                throw new IllegalArgumentException("Pessoa inativa não pode ter conta ativa");
            }
            conta.ativar();
        } else {
            conta.bloquear();
        }
        return carregar(id);
    }

    private ContaAcesso porId(Long id) {
        return contaRepository.findComPessoaEPerfisById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta de acesso não encontrada"));
    }

    private ContaAcesso carregar(Long id) {
        return porId(id);
    }

    private ContaAcesso bloquear(Long id) {
        return contaRepository.bloquearPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta de acesso não encontrada"));
    }
}
