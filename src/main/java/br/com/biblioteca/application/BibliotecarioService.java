package br.com.biblioteca.application;

import br.com.biblioteca.domain.Bibliotecario;
import br.com.biblioteca.domain.Status;
import br.com.biblioteca.exception.RecursoDuplicadoException;
import br.com.biblioteca.exception.RecursoNaoEncontradoException;
import br.com.biblioteca.domain.FuncaoBibliotecario;
import br.com.biblioteca.repository.BibliotecarioRepository;
import br.com.biblioteca.repository.PessoaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;

@Service
public class BibliotecarioService {

    private final BibliotecarioRepository bibliotecarioRepository;
    private final PessoaRepository pessoaRepository;

    public BibliotecarioService(
            BibliotecarioRepository bibliotecarioRepository,
            PessoaRepository pessoaRepository) {
        this.bibliotecarioRepository = bibliotecarioRepository;
        this.pessoaRepository = pessoaRepository;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Bibliotecario cadastrar(
            Long pessoaId,
            String matricula,
            FuncaoBibliotecario funcao,
            LocalDate dataAdmissao) {
        var pessoa = pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa não encontrada"));
        if (pessoa.getStatus() != Status.ATIVO) {
            throw new IllegalArgumentException("Pessoa inativa não pode receber o papel de bibliotecário");
        }
        if (bibliotecarioRepository.existsByPessoaId(pessoaId)) {
            throw new RecursoDuplicadoException("Pessoa já possui o papel de bibliotecário");
        }
        if (bibliotecarioRepository.existsByMatricula(matricula)) {
            throw new RecursoDuplicadoException("Matrícula já cadastrada");
        }
        return bibliotecarioRepository.save(
                new Bibliotecario(pessoa, matricula, funcao, dataAdmissao));
    }

    @Transactional(readOnly = true)
    public Bibliotecario buscarPorId(Long id) {
        return bibliotecarioRepository.findComPessoaById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Bibliotecário não encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<Bibliotecario> listar(Pageable pageable) {
        return bibliotecarioRepository.findAll(pageable);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Bibliotecario atualizar(Long id, String matricula, FuncaoBibliotecario funcao) {
        Bibliotecario bibliotecario = buscarPorId(id);
        if (bibliotecarioRepository.existsByMatriculaAndIdNot(matricula, id)) {
            throw new RecursoDuplicadoException("Matrícula já cadastrada");
        }
        bibliotecario.alterarDados(matricula, funcao);
        return bibliotecario;
    }
}
