package com.projeto.model;

import jakarta.persistence.*;

@Entity
@Table(name = "agendamentos")
public class Agendamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "quadra_id")
    private Quadra quadra;
    @Column(nullable = false)
    private java.time.LocalDate dataAgendamento;
    @Column(nullable = false)
    private java.time.LocalTime horaInicio;
    @Column(nullable = false)
    private java.time.LocalTime horaFim;
    @Column(nullable = false, length = 20)
    private String status;
    @Column(length = 1000)
    private String observacoes;
    @Column(nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal valorTotal;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario value) {
        this.usuario = value;
    }

    public Quadra getQuadra() {
        return quadra;
    }

    public void setQuadra(Quadra value) {
        this.quadra = value;
    }

    public java.time.LocalDate getDataAgendamento() {
        return dataAgendamento;
    }

    public void setDataAgendamento(java.time.LocalDate value) {
        this.dataAgendamento = value;
    }

    public java.time.LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(java.time.LocalTime value) {
        this.horaInicio = value;
    }

    public java.time.LocalTime getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(java.time.LocalTime value) {
        this.horaFim = value;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String value) {
        this.status = value;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String value) {
        this.observacoes = value;
    }

    public java.math.BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(java.math.BigDecimal value) {
        this.valorTotal = value;
    }
}
