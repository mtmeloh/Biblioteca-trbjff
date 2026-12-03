package br.com.biblioteca.application;

import br.com.biblioteca.domain.Pessoa;
import br.com.biblioteca.domain.Status;
import br.com.biblioteca.exception.RecursoDuplicadoException;
import br.com.biblioteca.exception.RecursoNaoEncontradoException;
import br.com.biblioteca.repository.PessoaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;

@Service
public class PessoaService {

    private final PessoaRepository repository;
    private final Clock clock;

    public PessoaService(PessoaRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public Pessoa cadastrar(String nome, String email, String cpf) {
        if (repository.existsByCpf(cpf)) {
            throw new RecursoDuplicadoException("CPF já cadastrado");
        }
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new RecursoDuplicadoException("E-mail já cadastrado");
        }
        return repository.save(new Pessoa(nome, email, cpf, LocalDate.now(clock)));
    }

    @Transactional(readOnly = true)
    public Pessoa buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa não encontrada"));
    }

    @Transactional(readOnly = true)
    public Page<Pessoa> listar(String termo, Status status, Pageable pageable) {
        Specification<Pessoa> specification = (root, query, builder) -> {
            var predicates = builder.conjunction();
            if (termo != null && !termo.isBlank()) {
                String padrao = "%" + termo.trim().toLowerCase(Locale.ROOT) + "%";
                predicates = builder.and(predicates, builder.or(
                        builder.like(builder.lower(root.get("nome")), padrao),
                        builder.like(builder.lower(root.get("email")), padrao),
                        builder.like(root.get("cpf"), padrao)));
            }
            if (status != null) {
                predicates = builder.and(predicates, builder.equal(root.get("status"), status));
            }
            return predicates;
        };
        return repository.findAll(specification, pageable);
    }

    @Transactional
    public Pessoa atualizar(Long id, String nome, String email, String cpf) {
        Pessoa pessoa = buscarPorId(id);
        if (repository.existsByCpfAndIdNot(cpf, id)) {
            throw new RecursoDuplicadoException("CPF já cadastrado");
        }
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new RecursoDuplicadoException("E-mail já cadastrado");
        }
        pessoa.alterarDados(nome, email, cpf);
        return pessoa;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Pessoa atualizarStatus(Long id, Status status) {
        Pessoa pessoa = buscarPorId(id);
        if (status == Status.ATIVO) {
            pessoa.ativar();
        } else {
            pessoa.inativar();
        }
        return pessoa;
    }
}
