package br.com.biblioteca.domain;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "exemplar")
public class Exemplar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_acervo", nullable = false, length = 40, unique = true)
    private String codigoAcervo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusExemplar status;

    protected Exemplar() {
    }

    public Exemplar(Livro livro, String codigoAcervo) {
        this.livro = Objects.requireNonNull(livro, "Livro é obrigatório");
        if (codigoAcervo == null || codigoAcervo.isBlank()) {
            throw new IllegalArgumentException("Código de acervo é obrigatório");
        }
        this.codigoAcervo = codigoAcervo.trim();
        this.status = StatusExemplar.DISPONIVEL;
    }

    public void emprestar() {
        exigirStatus(StatusExemplar.DISPONIVEL, "Somente exemplares disponíveis podem ser emprestados");
        this.status = StatusExemplar.EMPRESTADO;
    }

    public void devolver() {
        exigirStatus(StatusExemplar.EMPRESTADO, "O exemplar não está emprestado");
        this.status = StatusExemplar.DISPONIVEL;
    }

    public void retirarDoAcervo() {
        exigirStatus(StatusExemplar.DISPONIVEL, "Somente exemplares disponíveis podem sair do acervo");
        this.status = StatusExemplar.INATIVO;
    }

    public Long getId() {
        return id;
    }

    public String getCodigoAcervo() {
        return codigoAcervo;
    }

    public Livro getLivro() {
        return livro;
    }

    public StatusExemplar getStatus() {
        return status;
    }

    private void exigirStatus(StatusExemplar esperado, String mensagem) {
        if (status != esperado) {
            throw new IllegalStateException(mensagem);
        }
    }
}
