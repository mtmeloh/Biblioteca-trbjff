package br.com.biblioteca.repository;

import br.com.biblioteca.domain.Leitor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeitorRepository extends JpaRepository<Leitor, Long> {

    boolean existsByPessoaId(Long pessoaId);

    Optional<Leitor> findByPessoaId(Long pessoaId);

    @EntityGraph(attributePaths = "pessoa")
    Page<Leitor> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "pessoa")
    Optional<Leitor> findComPessoaById(Long id);
}
