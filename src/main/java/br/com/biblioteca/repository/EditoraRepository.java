package br.com.biblioteca.repository;

import br.com.biblioteca.domain.Editora;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EditoraRepository extends JpaRepository<Editora, Long>, JpaSpecificationExecutor<Editora> {

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, Long id);
}
