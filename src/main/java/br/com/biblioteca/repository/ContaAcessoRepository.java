package br.com.biblioteca.repository;

import br.com.biblioteca.domain.ContaAcesso;
import br.com.biblioteca.domain.PerfilAcesso;
import br.com.biblioteca.domain.StatusContaAcesso;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ContaAcessoRepository extends JpaRepository<ContaAcesso, Long> {

    boolean existsByLoginIgnoreCase(String login);

    boolean existsByPessoaId(Long pessoaId);

    @EntityGraph(attributePaths = {"pessoa", "perfis"})
    Optional<ContaAcesso> findByLoginIgnoreCase(String login);

    @EntityGraph(attributePaths = {"pessoa", "perfis"})
    Optional<ContaAcesso> findComPessoaEPerfisById(Long id);

    @EntityGraph(attributePaths = {"pessoa", "perfis"})
    Page<ContaAcesso> findAll(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ContaAcesso c where c.id = :id")
    Optional<ContaAcesso> bloquearPorId(@Param("id") Long id);

    @Query("""
            select count(distinct c.id) from ContaAcesso c join c.perfis perfil
            where c.status = :status and perfil = :perfil
            """)
    long contarAtivasComPerfil(
            @Param("status") StatusContaAcesso status,
            @Param("perfil") PerfilAcesso perfil);

    @Query("select count(c) from ContaAcesso c")
    long contarTodas();
}
