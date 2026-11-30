package com.projeto.model;
import jakarta.persistence.*;
@Entity @Table(name="planos") public class Plano {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=100) private String nome;
    @Column(length=1000) private String descricao;
    @Column(nullable=false, precision=10, scale=2) private java.math.BigDecimal preco;
    @Column(nullable=false) private Integer duracaoDias;
    @Column(nullable=false, precision=5, scale=2) private java.math.BigDecimal descontoPercentual;
    @Column(nullable=false) private Boolean ativo;
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getNome() {
        return nome;
    }
    public void setNome(String value) {
        this.nome = value;
    }
    public String getDescricao() {
        return descricao;
    }
    public void setDescricao(String value) {
        this.descricao = value;
    }
    public java.math.BigDecimal getPreco() {
        return preco;
    }
    public void setPreco(java.math.BigDecimal value) {
        this.preco = value;
    }
    public Integer getDuracaoDias() {
        return duracaoDias;
    }
    public void setDuracaoDias(Integer value) {
        this.duracaoDias = value;
    }
    public java.math.BigDecimal getDescontoPercentual() {
        return descontoPercentual;
    }
    public void setDescontoPercentual(java.math.BigDecimal value) {
        this.descontoPercentual = value;
    }
    public Boolean getAtivo() {
        return ativo;
    }
    public void setAtivo(Boolean value) {
        this.ativo = value;
    }
}
