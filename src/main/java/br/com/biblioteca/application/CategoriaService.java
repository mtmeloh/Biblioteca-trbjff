package br.com.biblioteca.application;

import br.com.biblioteca.domain.Categoria;
import br.com.biblioteca.domain.Status;
import br.com.biblioteca.exception.RecursoDuplicadoException;
import br.com.biblioteca.exception.RecursoEmUsoException;
import br.com.biblioteca.exception.RecursoNaoEncontradoException;
import br.com.biblioteca.repository.CategoriaRepository;
import br.com.biblioteca.repository.LivroRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;
    private final LivroRepository livroRepository;

    public CategoriaService(CategoriaRepository repository, LivroRepository livroRepository) {
        this.repository = repository;
        this.livroRepository = livroRepository;
    }

    @Transactional
    public Categoria cadastrar(String nome) {
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RecursoDuplicadoException("Nome da categoria já cadastrado");
        }
        return repository.save(new Categoria(nome));
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada"));
    }

    @Transactional(readOnly = true)
    public Page<Categoria> listar(String nome, Status status, Pageable pageable) {
        Specification<Categoria> specification = (root, query, builder) -> {
            var predicates = builder.conjunction();
            if (nome != null && !nome.isBlank()) {
                predicates = builder.and(predicates,
                        builder.like(builder.lower(root.get("nome")), "%" + nome.trim().toLowerCase() + "%"));
            }
            if (status != null) {
                predicates = builder.and(predicates, builder.equal(root.get("status"), status));
            }
            return predicates;
        };
        return repository.findAll(specification, pageable);
    }

    @Transactional
    public Categoria atualizar(Long id, String nome) {
        Categoria categoria = buscarPorId(id);
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RecursoDuplicadoException("Nome da categoria já cadastrado");
        }
        categoria.alterarNome(nome);
        return categoria;
    }

    @Transactional
    public Categoria atualizarStatus(Long id, Status status) {
        Categoria categoria = buscarPorId(id);
        if (status == Status.ATIVO) {
            categoria.ativar();
        } else {
            categoria.inativar();
        }
        return categoria;
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarPorId(id);
        if (livroRepository.existsByCategoria_Id(id)) {
            throw new RecursoEmUsoException("Categoria possui livros associados");
        }
        repository.delete(categoria);
    }
}
