package br.com.biblioteca.repository;

import br.com.biblioteca.domain.Exemplar;
import br.com.biblioteca.domain.StatusExemplar;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {

    long countByLivroIdAndStatus(Long livroId, StatusExemplar status);

    boolean existsByLivroId(Long livroId);

    boolean existsByLivroIdAndStatus(Long livroId, StatusExemplar status);

    @EntityGraph(attributePaths = "livro")
    List<Exemplar> findByLivroIdOrderById(Long livroId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Exemplar e where e.id in :ids order by e.id")
    List<Exemplar> bloquearPorIds(@Param("ids") Collection<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select e from Exemplar e
            where e.livro.id = :livroId and e.status = :status
            order by e.id
            """)
    List<Exemplar> bloquearPorLivroEStatus(
            @Param("livroId") Long livroId,
            @Param("status") StatusExemplar status,
            Pageable pageable);
}
