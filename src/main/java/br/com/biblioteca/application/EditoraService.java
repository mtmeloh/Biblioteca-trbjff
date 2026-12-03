package br.com.biblioteca.application;

import br.com.biblioteca.domain.Editora;
import br.com.biblioteca.domain.Status;
import br.com.biblioteca.exception.RecursoDuplicadoException;
import br.com.biblioteca.exception.RecursoEmUsoException;
import br.com.biblioteca.exception.RecursoNaoEncontradoException;
import br.com.biblioteca.repository.EditoraRepository;
import br.com.biblioteca.repository.LivroRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EditoraService {

    private final EditoraRepository repository;
    private final LivroRepository livroRepository;

    public EditoraService(EditoraRepository repository, LivroRepository livroRepository) {
        this.repository = repository;
        this.livroRepository = livroRepository;
    }

    @Transactional
    public Editora cadastrar(String razaoSocial, String cnpj) {
        if (repository.existsByCnpj(cnpj)) {
            throw new RecursoDuplicadoException("CNPJ da editora já cadastrado");
        }
        return repository.save(new Editora(razaoSocial, cnpj));
    }

    @Transactional(readOnly = true)
    public Editora buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Editora não encontrada"));
    }

    @Transactional(readOnly = true)
    public Page<Editora> listar(String nome, Status status, Pageable pageable) {
        Specification<Editora> specification = (root, query, builder) -> {
            var predicates = builder.conjunction();
            if (nome != null && !nome.isBlank()) {
                predicates = builder.and(predicates,
                        builder.like(builder.lower(root.get("razaoSocial")), "%" + nome.trim().toLowerCase() + "%"));
            }
            if (status != null) {
                predicates = builder.and(predicates, builder.equal(root.get("status"), status));
            }
            return predicates;
        };
        return repository.findAll(specification, pageable);
    }

    @Transactional
    public Editora atualizar(Long id, String razaoSocial, String cnpj) {
        Editora editora = buscarPorId(id);
        if (repository.existsByCnpjAndIdNot(cnpj, id)) {
            throw new RecursoDuplicadoException("CNPJ da editora já cadastrado");
        }
        editora.alterarDados(razaoSocial, cnpj);
        return editora;
    }

    @Transactional
    public Editora atualizarStatus(Long id, Status status) {
        Editora editora = buscarPorId(id);
        if (status == Status.ATIVO) {
            editora.ativar();
        } else {
            editora.inativar();
        }
        return editora;
    }

    @Transactional
    public void excluir(Long id) {
        Editora editora = buscarPorId(id);
        if (livroRepository.existsByEditora_Id(id)) {
            throw new RecursoEmUsoException("Editora possui livros associados");
        }
        repository.delete(editora);
    }
}
