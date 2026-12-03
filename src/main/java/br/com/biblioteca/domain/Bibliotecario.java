package br.com.biblioteca.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "bibliotecario")
public class Bibliotecario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pessoa_id", nullable = false, unique = true)
    private Pessoa pessoa;

    @Column(nullable = false, length = 30, unique = true)
    private String matricula;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FuncaoBibliotecario funcao;

    @Column(name = "data_admissao", nullable = false)
    private LocalDate dataAdmissao;

    protected Bibliotecario() {
    }

    public Bibliotecario(
            Pessoa pessoa,
            String matricula,
            FuncaoBibliotecario funcao,
            LocalDate dataAdmissao) {
        this.pessoa = Objects.requireNonNull(pessoa, "Pessoa é obrigatória");
        this.matricula = textoObrigatorio(matricula, "Matrícula é obrigatória");
        this.funcao = Objects.requireNonNull(funcao, "Função é obrigatória");
        this.dataAdmissao = Objects.requireNonNull(dataAdmissao, "Data de admissão é obrigatória");
    }

    public void alterarDados(String matricula, FuncaoBibliotecario funcao) {
        this.matricula = textoObrigatorio(matricula, "Matrícula é obrigatória");
        this.funcao = Objects.requireNonNull(funcao, "Função é obrigatória");
    }

    public Long getId() {
        return id;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public String getMatricula() {
        return matricula;
    }

    public FuncaoBibliotecario getFuncao() {
        return funcao;
    }

    public LocalDate getDataAdmissao() {
        return dataAdmissao;
    }

    private static String textoObrigatorio(String texto, String mensagem) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return texto.trim();
    }
}
