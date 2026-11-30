package com.projeto.model;
import jakarta.persistence.*;
@Entity @Table(name="permissoes") public class Permissao {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=40) private String nome;
    @Column(nullable=false, length=160) private String descricao;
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
}
