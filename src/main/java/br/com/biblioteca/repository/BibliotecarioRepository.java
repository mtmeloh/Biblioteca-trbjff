package br.com.biblioteca.repository;

import br.com.biblioteca.domain.Bibliotecario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BibliotecarioRepository extends JpaRepository<Bibliotecario, Long> {

    boolean existsByPessoaId(Long pessoaId);

    boolean existsByMatricula(String matricula);

    boolean existsByMatriculaAndIdNot(String matricula, Long id);

    @EntityGraph(attributePaths = "pessoa")
    Page<Bibliotecario> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "pessoa")
    Optional<Bibliotecario> findComPessoaById(Long id);
}
