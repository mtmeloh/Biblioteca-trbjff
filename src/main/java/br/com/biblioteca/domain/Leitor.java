package br.com.biblioteca.domain;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "leitor")
public class Leitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pessoa_id", nullable = false, unique = true)
    private Pessoa pessoa;

    @Column(length = 30)
    private String telefone;

    protected Leitor() {
    }

    public Leitor(Pessoa pessoa, String telefone) {
        this.pessoa = Objects.requireNonNull(pessoa, "Pessoa é obrigatória");
        this.telefone = normalizarTelefone(telefone);
    }

    public void alterarTelefone(String telefone) {
        this.telefone = normalizarTelefone(telefone);
    }

    public Long getId() {
        return id;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public String getTelefone() {
        return telefone;
    }

    private static String normalizarTelefone(String telefone) {
        return telefone == null || telefone.isBlank() ? null : telefone.trim();
    }
}
