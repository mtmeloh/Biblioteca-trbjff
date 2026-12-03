package br.com.biblioteca.repository;

import br.com.biblioteca.domain.Livro;
import br.com.biblioteca.domain.Status;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Locale;

public final class LivroSpecifications {

    private LivroSpecifications() {
    }

    public static Specification<Livro> filtros(
            String texto,
            Long categoriaId,
            Long editoraId,
            Status status,
            Boolean disponivel) {
        return (root, query, builder) -> {
            var predicates = builder.conjunction();
            if (texto != null && !texto.isBlank()) {
                String termo = "%" + texto.trim().toLowerCase(Locale.ROOT) + "%";
                predicates = builder.and(predicates, builder.or(
                        builder.like(builder.lower(root.get("descricao")), termo),
                        builder.like(builder.lower(root.get("codigoBarras")), termo)));
            }
            if (categoriaId != null) {
                predicates = builder.and(predicates,
                        builder.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (editoraId != null) {
                predicates = builder.and(predicates,
                        builder.equal(root.get("editora").get("id"), editoraId));
            }
            if (status != null) {
                predicates = builder.and(predicates, builder.equal(root.get("status"), status));
            }
            if (Boolean.TRUE.equals(disponivel)) {
                predicates = builder.and(predicates,
                        builder.greaterThan(root.get("saldoEstoque"), BigDecimal.ZERO));
            }
            return predicates;
        };
    }
}
