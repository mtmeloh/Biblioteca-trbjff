package br.com.biblioteca.repository;

import br.com.biblioteca.domain.Livro;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long>, JpaSpecificationExecutor<Livro> {

    Optional<Livro> findByCodigoBarras(String codigoBarras);

    boolean existsByCodigoBarras(String codigoBarras);

    boolean existsByCodigoBarrasAndIdNot(String codigoBarras, Long id);

    boolean existsByCategoria_Id(Long categoriaId);

    boolean existsByEditora_Id(Long editoraId);

    @EntityGraph(attributePaths = {"categoria", "editora"})
    Optional<Livro> findComCategoriaEEditoraById(Long id);

    @EntityGraph(attributePaths = {"categoria", "editora"})
    Page<Livro> findAll(org.springframework.data.jpa.domain.Specification<Livro> specification, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Livro l where l.id = :id")
    Optional<Livro> bloquearPorId(@Param("id") Long id);
}
