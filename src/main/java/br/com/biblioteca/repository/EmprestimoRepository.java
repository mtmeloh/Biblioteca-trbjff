package br.com.biblioteca.repository;

import br.com.biblioteca.domain.Emprestimo;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long>, JpaSpecificationExecutor<Emprestimo> {

    @EntityGraph(attributePaths = {
            "leitor.pessoa",
            "bibliotecario.pessoa",
            "itens.exemplar.livro"
    })
    Page<Emprestimo> findAll(Specification<Emprestimo> specification, Pageable pageable);

    @EntityGraph(attributePaths = {
            "leitor.pessoa",
            "bibliotecario.pessoa",
            "itens.exemplar.livro"
    })
    Optional<Emprestimo> findComDetalhesById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Emprestimo e where e.id = :id")
    Optional<Emprestimo> bloquearPorId(@Param("id") Long id);
}
