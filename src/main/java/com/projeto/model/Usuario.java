package com.projeto.model;
import jakarta.persistence.*;
@Entity @Table(name="usuarios") public class Usuario {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=100) private String nome;
    @Column(nullable=false, unique=true, length=60) private String username;
    @Column(nullable=false, unique=true, length=160) private String email;
    @com.fasterxml.jackson.annotation.JsonIgnore @Column(nullable=false) private String senha;
    @Column(length=25) private String telefone;
    @ManyToMany(fetch=FetchType.EAGER) @JoinTable(name="usuario_permissoes", joinColumns=@JoinColumn(name="usuario_id"), inverseJoinColumns=@JoinColumn(name="permissao_id")) private java.util.Set<Permissao> permissoes = new java.util.HashSet<>();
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
    public String getUsername() {
        return username;
    }
    public void setUsername(String value) {
        this.username = value;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String value) {
        this.email = value;
    }
    public String getSenha() {
        return senha;
    }
    public void setSenha(String value) {
        this.senha = value;
    }
    public String getTelefone() {
        return telefone;
    }
    public void setTelefone(String value) {
        this.telefone = value;
    }
    public java.util.Set<Permissao> getPermissoes() {
        return permissoes;
    }
    public void setPermissoes(java.util.Set<Permissao> value) {
        this.permissoes = value;
    }
}
