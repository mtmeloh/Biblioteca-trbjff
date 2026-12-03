package br.com.biblioteca.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Entity
@Table(name = "item_emprestimo")
public class ItemEmprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "emprestimo_id", nullable = false)
    private Emprestimo emprestimo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exemplar_id", nullable = false)
    private Exemplar exemplar;

    @Column(name = "data_prevista_devolucao", nullable = false)
    private LocalDate dataPrevistaDevolucao;

    @Column(name = "multa_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal multaDiaria;

    @Column(name = "data_devolucao")
    private LocalDate dataDevolucao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusItemEmprestimo status;

    protected ItemEmprestimo() {
    }

    ItemEmprestimo(Exemplar exemplar, LocalDate dataPrevistaDevolucao, BigDecimal multaDiaria) {
        this.exemplar = Objects.requireNonNull(exemplar, "Exemplar é obrigatório");
        this.dataPrevistaDevolucao = Objects.requireNonNull(
                dataPrevistaDevolucao,
                "Data prevista para devolução é obrigatória");
        this.multaDiaria = validarMulta(multaDiaria);
        this.status = StatusItemEmprestimo.EM_ABERTO;
    }

    void associarEmprestimo(Emprestimo emprestimo) {
        this.emprestimo = Objects.requireNonNull(emprestimo, "Empréstimo é obrigatório");
    }

    public void devolver(LocalDate dataDevolucao) {
        if (status != StatusItemEmprestimo.EM_ABERTO) {
            throw new IllegalStateException("Somente itens em aberto podem ser devolvidos");
        }
        this.dataDevolucao = Objects.requireNonNull(dataDevolucao, "Data de devolução é obrigatória");
        this.status = StatusItemEmprestimo.DEVOLVIDO;
    }

    public void cancelar() {
        if (status != StatusItemEmprestimo.EM_ABERTO) {
            throw new IllegalStateException("Somente itens em aberto podem ser cancelados");
        }
        this.status = StatusItemEmprestimo.CANCELADO;
    }

    public long diasAtraso(LocalDate dataReferencia) {
        LocalDate dataFim = dataDevolucao != null ? dataDevolucao : dataReferencia;
        return Math.max(0, ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataFim));
    }

    public BigDecimal calcularMulta(LocalDate dataReferencia) {
        return multaDiaria
                .multiply(BigDecimal.valueOf(diasAtraso(dataReferencia)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public BigDecimal getMultaDiaria() {
        return multaDiaria;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public StatusItemEmprestimo getStatus() {
        return status;
    }

    private static BigDecimal validarMulta(BigDecimal multaDiaria) {
        Objects.requireNonNull(multaDiaria, "Multa diária é obrigatória");
        if (multaDiaria.signum() < 0) {
            throw new IllegalArgumentException("Multa diária não pode ser negativa");
        }
        return multaDiaria.setScale(2, RoundingMode.HALF_UP);
    }
}
