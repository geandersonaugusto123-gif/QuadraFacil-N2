package com.projeto.model;
import jakarta.persistence.*;
@Entity @Table(name="assinaturas") public class Assinatura {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false, fetch=FetchType.EAGER) @JoinColumn(name="usuario_id") private Usuario usuario;
    @ManyToOne(optional=false, fetch=FetchType.EAGER) @JoinColumn(name="plano_id") private Plano plano;
    @Column(nullable=false) private java.time.LocalDate dataInicio;
    @Column(nullable=false) private java.time.LocalDate dataFim;
    @Column(nullable=false, length=20) private String status;
    @Column(nullable=false, precision=10, scale=2) private java.math.BigDecimal valorContratado;
    @Column(nullable=false, precision=5, scale=2) private java.math.BigDecimal descontoContratado;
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
    public Plano getPlano() {
        return plano;
    }
    public void setPlano(Plano value) {
        this.plano = value;
    }
    public java.time.LocalDate getDataInicio() {
        return dataInicio;
    }
    public void setDataInicio(java.time.LocalDate value) {
        this.dataInicio = value;
    }
    public java.time.LocalDate getDataFim() {
        return dataFim;
    }
    public void setDataFim(java.time.LocalDate value) {
        this.dataFim = value;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String value) {
        this.status = value;
    }
    public java.math.BigDecimal getValorContratado() {
        return valorContratado;
    }
    public void setValorContratado(java.math.BigDecimal value) {
        this.valorContratado = value;
    }
    public java.math.BigDecimal getDescontoContratado() {
        return descontoContratado;
    }
    public void setDescontoContratado(java.math.BigDecimal value) {
        this.descontoContratado = value;
    }
}
