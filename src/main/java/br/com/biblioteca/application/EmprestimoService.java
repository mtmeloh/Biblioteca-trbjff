package br.com.biblioteca.application;

import br.com.biblioteca.domain.*;
import br.com.biblioteca.exception.RecursoNaoEncontradoException;
import br.com.biblioteca.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final LeitorRepository leitorRepository;
    private final BibliotecarioRepository bibliotecarioRepository;
    private final ExemplarRepository exemplarRepository;
    private final LivroRepository livroRepository;
    private final Clock clock;
    private final BigDecimal multaDiaria;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            LeitorRepository leitorRepository,
            BibliotecarioRepository bibliotecarioRepository,
            ExemplarRepository exemplarRepository,
            LivroRepository livroRepository,
            Clock clock,
            @Value("${app.biblioteca.multa-diaria:2.00}") BigDecimal multaDiaria) {
        this.emprestimoRepository = emprestimoRepository;
        this.leitorRepository = leitorRepository;
        this.bibliotecarioRepository = bibliotecarioRepository;
        this.exemplarRepository = exemplarRepository;
        this.livroRepository = livroRepository;
        this.clock = clock;
        this.multaDiaria = multaDiaria;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('OPERADOR', 'ADMINISTRADOR')")
    public Emprestimo criar(
            Long leitorId,
            Long bibliotecarioId,
            LocalDate dataPrevistaDevolucao,
            List<Long> exemplarIds) {
        if (dataPrevistaDevolucao == null || !dataPrevistaDevolucao.isAfter(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Data prevista de devolução deve ser futura");
        }
        if (exemplarIds == null || exemplarIds.isEmpty()) {
            throw new IllegalArgumentException("Empréstimo precisa possuir ao menos um exemplar");
        }
        List<Long> idsOrdenados = exemplarIds.stream().sorted().toList();
        if (new HashSet<>(idsOrdenados).size() != idsOrdenados.size()) {
            throw new IllegalArgumentException("O mesmo exemplar não pode aparecer duas vezes no empréstimo");
        }

        Leitor leitor = leitorRepository.findComPessoaById(leitorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Leitor não encontrado"));
        Bibliotecario bibliotecario = bibliotecarioRepository.findComPessoaById(bibliotecarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Bibliotecário não encontrado"));
        validarPessoaAtiva(leitor.getPessoa(), "Leitor");
        validarPessoaAtiva(bibliotecario.getPessoa(), "Bibliotecário");

        List<Exemplar> preselecionados = exemplarRepository.findAllById(idsOrdenados);
        if (preselecionados.size() != idsOrdenados.size()) {
            throw new RecursoNaoEncontradoException("Um ou mais exemplares não foram encontrados");
        }

        List<Long> livroIds = preselecionados.stream()
                .map(exemplar -> exemplar.getLivro().getId())
                .distinct()
                .sorted()
                .toList();
        Map<Long, Livro> livrosBloqueados = bloquearLivros(livroIds);
        List<Exemplar> exemplares = exemplarRepository.bloquearPorIds(idsOrdenados);
        if (exemplares.size() != idsOrdenados.size()) {
            throw new RecursoNaoEncontradoException("Um ou mais exemplares não foram encontrados");
        }

        for (Exemplar exemplar : exemplares) {
            if (exemplar.getStatus() != StatusExemplar.DISPONIVEL) {
                throw new IllegalStateException(
                        "Exemplar " + exemplar.getCodigoAcervo() + " não está disponível");
            }
            Livro livro = livrosBloqueados.get(exemplar.getLivro().getId());
            if (livro.getStatus() != Status.ATIVO) {
                throw new IllegalStateException("Livro inativo não pode ser emprestado");
            }
        }

        Emprestimo emprestimo = new Emprestimo(
                leitor,
                bibliotecario,
                LocalDateTime.now(clock));
        for (Exemplar exemplar : exemplares) {
            exemplar.emprestar();
            livrosBloqueados.get(exemplar.getLivro().getId())
                    .retirarEstoque(BigDecimal.ONE);
            emprestimo.adicionarItem(exemplar, dataPrevistaDevolucao, multaDiaria);
        }
        return emprestimoRepository.save(emprestimo);
    }

    @Transactional(readOnly = true)
    public Emprestimo buscarPorId(Long id) {
        return emprestimoRepository.findComDetalhesById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo não encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> listar(
            Long leitorId,
            StatusEmprestimo status,
            LocalDate inicio,
            LocalDate fim,
            Pageable pageable) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Data inicial não pode ser posterior à data final");
        }
        LocalDateTime inicioData = inicio == null ? null : inicio.atStartOfDay();
        LocalDateTime fimExclusivo = fim == null ? null : fim.plusDays(1).atStartOfDay();
        return emprestimoRepository.findAll(
                EmprestimoSpecifications.filtros(leitorId, status, inicioData, fimExclusivo),
                pageable);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('OPERADOR', 'ADMINISTRADOR')")
    public Emprestimo devolverItem(Long emprestimoId, Long itemId) {
        Emprestimo emprestimo = bloquearEmprestimo(emprestimoId);
        ItemEmprestimo item = emprestimo.getItens().stream()
                .filter(atual -> Objects.equals(atual.getId(), itemId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item não pertence ao empréstimo"));
        if (item.getStatus() != StatusItemEmprestimo.EM_ABERTO) {
            throw new IllegalStateException("Item não está em aberto");
        }

        Long livroId = item.getExemplar().getLivro().getId();
        Livro livro = bloquearLivro(livroId);
        Exemplar exemplar = exemplarRepository.bloquearPorIds(
                        List.of(item.getExemplar().getId()))
                .stream()
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Exemplar não encontrado"));
        LocalDate hoje = LocalDate.now(clock);
        if (hoje.isBefore(emprestimo.getDataEmprestimo().toLocalDate())) {
            throw new IllegalStateException("Data de devolução não pode anteceder o empréstimo");
        }
        emprestimo.devolverItem(itemId, hoje);
        exemplar.devolver();
        livro.receberEstoque(BigDecimal.ONE);
        return emprestimo;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('OPERADOR', 'ADMINISTRADOR')")
    public Emprestimo cancelar(Long emprestimoId) {
        Emprestimo emprestimo = bloquearEmprestimo(emprestimoId);
        if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new IllegalStateException("Somente empréstimos ativos podem ser cancelados");
        }
        List<ItemEmprestimo> itens = emprestimo.getItens();
        if (itens.stream().anyMatch(item -> item.getStatus() != StatusItemEmprestimo.EM_ABERTO)) {
            throw new IllegalStateException("Empréstimo com devolução registrada não pode ser cancelado");
        }
        List<Long> livroIds = itens.stream()
                .map(item -> item.getExemplar().getLivro().getId())
                .distinct()
                .sorted()
                .toList();
        Map<Long, Livro> livrosBloqueados = bloquearLivros(livroIds);
        List<Long> exemplarIds = itens.stream()
                .map(item -> item.getExemplar().getId())
                .sorted()
                .toList();
        List<Exemplar> exemplares = exemplarRepository.bloquearPorIds(exemplarIds);
        if (exemplares.size() != exemplarIds.size()) {
            throw new RecursoNaoEncontradoException("Um ou mais exemplares não foram encontrados");
        }

        emprestimo.cancelar();
        for (Exemplar exemplar : exemplares) {
            exemplar.devolver();
            livrosBloqueados.get(exemplar.getLivro().getId())
                    .receberEstoque(BigDecimal.ONE);
        }
        return emprestimo;
    }

    private Emprestimo bloquearEmprestimo(Long id) {
        return emprestimoRepository.bloquearPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo não encontrado"));
    }

    private Livro bloquearLivro(Long id) {
        return livroRepository.bloquearPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));
    }

    private Map<Long, Livro> bloquearLivros(List<Long> ids) {
        Map<Long, Livro> livros = new LinkedHashMap<>();
        for (Long id : ids) {
            livros.put(id, bloquearLivro(id));
        }
        return livros;
    }

    private void validarPessoaAtiva(Pessoa pessoa, String papel) {
        if (pessoa.getStatus() != Status.ATIVO) {
            throw new IllegalArgumentException(papel + " inativo não pode participar de empréstimo");
        }
    }
}
