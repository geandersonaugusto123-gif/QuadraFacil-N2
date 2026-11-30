package com.projeto.model;
import jakarta.persistence.*;
@Entity @Table(name="quadras") public class Quadra {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=100) private String nome;
    @Column(nullable=false, length=20) private String tipo;
    @Column(length=1000) private String descricao;
    @Column(nullable=false, precision=10, scale=2) private java.math.BigDecimal precoHora;
    @Column(nullable=false, length=20) private String status;
    private String imagemUrl;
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
    public String getTipo() {
        return tipo;
    }
    public void setTipo(String value) {
        this.tipo = value;
    }
    public String getDescricao() {
        return descricao;
    }
    public void setDescricao(String value) {
        this.descricao = value;
    }
    public java.math.BigDecimal getPrecoHora() {
        return precoHora;
    }
    public void setPrecoHora(java.math.BigDecimal value) {
        this.precoHora = value;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String value) {
        this.status = value;
    }
    public String getImagemUrl() {
        return imagemUrl;
    }
    public void setImagemUrl(String value) {
        this.imagemUrl = value;
    }
}
