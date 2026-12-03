package br.com.biblioteca.application;

import br.com.biblioteca.domain.Categoria;
import br.com.biblioteca.domain.Editora;
import br.com.biblioteca.domain.Exemplar;
import br.com.biblioteca.domain.Livro;
import br.com.biblioteca.domain.Status;
import br.com.biblioteca.domain.StatusExemplar;
import br.com.biblioteca.exception.RecursoDuplicadoException;
import br.com.biblioteca.exception.RecursoEmUsoException;
import br.com.biblioteca.exception.RecursoNaoEncontradoException;
import br.com.biblioteca.repository.CategoriaRepository;
import br.com.biblioteca.repository.EditoraRepository;
import br.com.biblioteca.repository.ExemplarRepository;
import br.com.biblioteca.repository.LivroRepository;
import br.com.biblioteca.repository.LivroSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final CategoriaRepository categoriaRepository;
    private final EditoraRepository editoraRepository;
    private final ExemplarRepository exemplarRepository;

    public LivroService(
            LivroRepository livroRepository,
            CategoriaRepository categoriaRepository,
            EditoraRepository editoraRepository,
            ExemplarRepository exemplarRepository) {
        this.livroRepository = livroRepository;
        this.categoriaRepository = categoriaRepository;
        this.editoraRepository = editoraRepository;
        this.exemplarRepository = exemplarRepository;
    }

    @Transactional
    public Livro cadastrar(Livro livro, Long categoriaId, Long editoraId) {
        if (livroRepository.existsByCodigoBarras(livro.getCodigoBarras())) {
            throw new RecursoDuplicadoException("Código de barras já cadastrado");
        }
        Categoria categoria = categoriaAtiva(categoriaId);
        livro.associarCategoria(categoria);
        livro.associarEditora(editoraId == null ? null : editoraAtiva(editoraId));
        Livro salvo = livroRepository.save(livro);
        exemplarRepository.saveAll(criarExemplares(salvo, salvo.quantidadeEstoque()));
        return carregar(salvo.getId());
    }

    @Transactional(readOnly = true)
    public Livro buscarPorId(Long id) {
        return carregar(id);
    }

    @Transactional(readOnly = true)
    public Page<Livro> listar(
            String texto,
            Long categoriaId,
            Long editoraId,
            Status status,
            Boolean disponivel,
            Pageable pageable) {
        return livroRepository.findAll(
                LivroSpecifications.filtros(texto, categoriaId, editoraId, status, disponivel),
                pageable);
    }

    @Transactional
    public Livro atualizar(
            Long id,
            String descricao,
            BigDecimal valorUnitario,
            BigDecimal estoqueMinimo,
            Long categoriaId,
            Long editoraId) {
        Livro livro = bloquearLivro(id);
        if (livroRepository.existsByCodigoBarrasAndIdNot(livro.getCodigoBarras(), id)) {
            throw new RecursoDuplicadoException("Código de barras já cadastrado");
        }
        Categoria categoria = categoriaAtiva(categoriaId);
        Editora editora = editoraId == null ? null : editoraAtiva(editoraId);
        livro.alterarDados(descricao, valorUnitario, estoqueMinimo, categoria, editora);
        return carregar(id);
    }

    @Transactional
    public Livro atualizarStatus(Long id, Status status) {
        Livro livro = bloquearLivro(id);
        if (status == Status.ATIVO) {
            livro.ativar();
        } else {
            livro.inativar();
        }
        return carregar(id);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void excluir(Long id) {
        Livro livro = bloquearLivro(id);
        if (exemplarRepository.existsByLivroId(id)) {
            throw new RecursoEmUsoException("Livro possui exemplares ou histórico de circulação");
        }
        livroRepository.delete(livro);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('OPERADOR', 'ADMINISTRADOR')")
    public List<Exemplar> receberEstoque(Long livroId, int quantidade) {
        Livro livro = bloquearLivro(livroId);
        if (livro.getStatus() != Status.ATIVO) {
            throw new IllegalStateException("Não é possível adicionar exemplares a um livro inativo");
        }
        BigDecimal movimento = BigDecimal.valueOf(quantidade);
        livro.receberEstoque(movimento);
        return exemplarRepository.saveAll(criarExemplares(livro, quantidade));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('OPERADOR', 'ADMINISTRADOR')")
    public List<Exemplar> retirarEstoque(Long livroId, int quantidade) {
        Livro livro = bloquearLivro(livroId);
        if (livro.quantidadeEstoque() < quantidade) {
            throw new IllegalArgumentException("Quantidade indisponível no acervo");
        }
        List<Exemplar> disponiveis = exemplarRepository.bloquearPorLivroEStatus(
                livroId,
                StatusExemplar.DISPONIVEL,
                PageRequest.of(0, quantidade, Sort.by("id").ascending()));
        if (disponiveis.size() != quantidade) {
            throw new IllegalStateException("Saldo do livro diverge dos exemplares disponíveis");
        }
        disponiveis.forEach(Exemplar::retirarDoAcervo);
        livro.retirarEstoque(BigDecimal.valueOf(quantidade));
        return disponiveis;
    }

    @Transactional(readOnly = true)
    public List<Exemplar> listarExemplares(Long livroId) {
        buscarPorId(livroId);
        return exemplarRepository.findByLivroIdOrderById(livroId);
    }

    @Transactional(readOnly = true)
    public long contarExemplares(Long livroId, StatusExemplar status) {
        return exemplarRepository.countByLivroIdAndStatus(livroId, status);
    }

    private Categoria categoriaAtiva(Long categoriaId) {
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada"));
        if (categoria.getStatus() != Status.ATIVO) {
            throw new IllegalArgumentException("Categoria inativa não pode receber livros");
        }
        return categoria;
    }

    private Editora editoraAtiva(Long editoraId) {
        Editora editora = editoraRepository.findById(editoraId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Editora não encontrada"));
        if (editora.getStatus() != Status.ATIVO) {
            throw new IllegalArgumentException("Editora inativa não pode ser associada a livros");
        }
        return editora;
    }

    private Livro bloquearLivro(Long id) {
        return livroRepository.bloquearPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));
    }

    private Livro carregar(Long id) {
        return livroRepository.findComCategoriaEEditoraById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));
    }

    private List<Exemplar> criarExemplares(Livro livro, int quantidade) {
        return java.util.stream.IntStream.range(0, quantidade)
                .mapToObj(ignored -> new Exemplar(livro, "BIB-" + UUID.randomUUID()))
                .toList();
    }
}
