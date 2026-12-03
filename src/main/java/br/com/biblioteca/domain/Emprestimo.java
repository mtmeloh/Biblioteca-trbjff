package br.com.biblioteca.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "emprestimo")
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "leitor_id", nullable = false)
    private Leitor leitor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bibliotecario_id", nullable = false)
    private Bibliotecario bibliotecario;

    @Column(name = "data_emprestimo", nullable = false)
    private LocalDateTime dataEmprestimo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusEmprestimo status;

    @OneToMany(mappedBy = "emprestimo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ItemEmprestimo> itens = new ArrayList<>();

    protected Emprestimo() {
    }

    public Emprestimo(Leitor leitor, Bibliotecario bibliotecario, LocalDateTime dataEmprestimo) {
        this.leitor = Objects.requireNonNull(leitor, "Leitor é obrigatório");
        this.bibliotecario = Objects.requireNonNull(bibliotecario, "Bibliotecário é obrigatório");
        this.dataEmprestimo = Objects.requireNonNull(dataEmprestimo, "Data do empréstimo é obrigatória");
        this.status = StatusEmprestimo.ATIVO;
    }

    public ItemEmprestimo adicionarItem(
            Exemplar exemplar,
            LocalDate dataPrevistaDevolucao,
            BigDecimal multaDiaria) {
        if (status != StatusEmprestimo.ATIVO) {
            throw new IllegalStateException("Somente empréstimos ativos podem receber itens");
        }
        Objects.requireNonNull(exemplar, "Exemplar é obrigatório");
        boolean repetido = itens.stream().anyMatch(item ->
                item.getExemplar() == exemplar
                        || (item.getExemplar().getId() != null
                        && Objects.equals(item.getExemplar().getId(), exemplar.getId())));
        if (repetido) {
            throw new IllegalArgumentException("Exemplar já incluído no empréstimo");
        }
        ItemEmprestimo item = new ItemEmprestimo(exemplar, dataPrevistaDevolucao, multaDiaria);
        item.associarEmprestimo(this);
        itens.add(item);
        return item;
    }

    public void devolverItem(Long itemId, LocalDate dataDevolucao) {
        if (status != StatusEmprestimo.ATIVO) {
            throw new IllegalStateException("Somente empréstimos ativos podem receber devoluções");
        }
        ItemEmprestimo item = itens.stream()
                .filter(atual -> Objects.equals(atual.getId(), itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item não pertence ao empréstimo"));
        item.devolver(dataDevolucao);
        if (itens.stream().allMatch(atual -> atual.getStatus() != StatusItemEmprestimo.EM_ABERTO)) {
            status = StatusEmprestimo.CONCLUIDO;
        }
    }

    public void cancelar() {
        if (status != StatusEmprestimo.ATIVO) {
            throw new IllegalStateException("Somente empréstimos ativos podem ser cancelados");
        }
        if (itens.stream().anyMatch(item -> item.getStatus() != StatusItemEmprestimo.EM_ABERTO)) {
            throw new IllegalStateException("Empréstimo com item devolvido não pode ser cancelado");
        }
        itens.forEach(ItemEmprestimo::cancelar);
        status = StatusEmprestimo.CANCELADO;
    }

    public BigDecimal calcularMulta(LocalDate dataReferencia) {
        return itens.stream()
                .map(item -> item.calcularMulta(dataReferencia))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public Leitor getLeitor() {
        return leitor;
    }

    public Bibliotecario getBibliotecario() {
        return bibliotecario;
    }

    public LocalDateTime getDataEmprestimo() {
        return dataEmprestimo;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public List<ItemEmprestimo> getItens() {
        return List.copyOf(itens);
    }
}
