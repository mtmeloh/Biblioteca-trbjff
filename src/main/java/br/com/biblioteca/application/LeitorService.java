package br.com.biblioteca.application;

import br.com.biblioteca.domain.Leitor;
import br.com.biblioteca.domain.Status;
import br.com.biblioteca.exception.RecursoDuplicadoException;
import br.com.biblioteca.exception.RecursoNaoEncontradoException;
import br.com.biblioteca.repository.LeitorRepository;
import br.com.biblioteca.repository.PessoaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeitorService {

    private final LeitorRepository leitorRepository;
    private final PessoaRepository pessoaRepository;

    public LeitorService(LeitorRepository leitorRepository, PessoaRepository pessoaRepository) {
        this.leitorRepository = leitorRepository;
        this.pessoaRepository = pessoaRepository;
    }

    @Transactional
    public Leitor cadastrar(Long pessoaId, String telefone) {
        var pessoa = pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa não encontrada"));
        if (pessoa.getStatus() != Status.ATIVO) {
            throw new IllegalArgumentException("Pessoa inativa não pode receber o papel de leitor");
        }
        if (leitorRepository.existsByPessoaId(pessoaId)) {
            throw new RecursoDuplicadoException("Pessoa já possui o papel de leitor");
        }
        return leitorRepository.save(new Leitor(pessoa, telefone));
    }

    @Transactional(readOnly = true)
    public Leitor buscarPorId(Long id) {
        return leitorRepository.findComPessoaById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Leitor não encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<Leitor> listar(Pageable pageable) {
        return leitorRepository.findAll(pageable);
    }

    @Transactional
    public Leitor atualizarTelefone(Long id, String telefone) {
        Leitor leitor = buscarPorId(id);
        leitor.alterarTelefone(telefone);
        return leitor;
    }
}
