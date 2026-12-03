package br.com.biblioteca.repository;

import br.com.biblioteca.domain.Emprestimo;
import br.com.biblioteca.domain.StatusEmprestimo;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class EmprestimoSpecifications {

    private EmprestimoSpecifications() {
    }

    public static Specification<Emprestimo> filtros(
            Long leitorId,
            StatusEmprestimo status,
            LocalDateTime inicio,
            LocalDateTime fim) {
        return (root, query, builder) -> {
            var predicates = builder.conjunction();
            if (leitorId != null) {
                predicates = builder.and(predicates,
                        builder.equal(root.get("leitor").get("id"), leitorId));
            }
            if (status != null) {
                predicates = builder.and(predicates, builder.equal(root.get("status"), status));
            }
            if (inicio != null) {
                predicates = builder.and(predicates,
                        builder.greaterThanOrEqualTo(root.get("dataEmprestimo"), inicio));
            }
            if (fim != null) {
                predicates = builder.and(predicates,
                        builder.lessThan(root.get("dataEmprestimo"), fim));
            }
            return predicates;
        };
    }
}
