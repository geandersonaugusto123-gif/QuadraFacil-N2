package com.projeto.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;
public final class Requests {
    private Requests() {
    }
    public record Login(@NotBlank String username, @NotBlank String senha) {
    }
    public record Cadastro(@NotBlank @Size(max=100) String nome, @NotBlank @Pattern(regexp="[a-zA-Z0-9._-]{3,60}", message="Use 3 a 60 letras, números, pontos, hífen ou sublinhado") String username, @NotBlank @Email @Size(max=160) String email, @NotBlank @Size(min=6,max=72) String senha, @Size(max=25) String telefone) {
    }
    public record Usuario(@NotBlank @Size(max=100) String nome, @NotBlank @Pattern(regexp="[a-zA-Z0-9._-]{3,60}") String username, @NotBlank @Email @Size(max=160) String email, @Size(max=72) String senha, @Size(max=25) String telefone, @NotEmpty Set<@NotNull @Positive Long> permissaoIds) {
    }
    public record Permissao(@NotBlank @Pattern(regexp="[A-Z][A-Z0-9_]{1,39}") String nome, @NotBlank @Size(max=160) String descricao) {
    }
    public record Quadra(@NotBlank @Size(max=100) String nome, @NotBlank @Pattern(regexp="FUTSAL|SOCIETY|BASQUETE|VOLEI|TENIS") String tipo, @Size(max=1000) String descricao, @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal precoHora, @NotBlank @Pattern(regexp="DISPONIVEL|INDISPONIVEL|MANUTENCAO") String status) {
    }
    public record Agendamento(@NotNull @Positive Long usuarioId, @NotNull @Positive Long quadraId, @NotNull @FutureOrPresent LocalDate dataAgendamento, @NotNull LocalTime horaInicio, @NotNull LocalTime horaFim, @NotBlank @Pattern(regexp="PENDENTE|CONFIRMADO|CANCELADO|FINALIZADO") String status, @Size(max=1000) String observacoes) {
    }
    public record Plano(@NotBlank @Size(max=100) String nome, @Size(max=1000) String descricao, @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal preco, @NotNull @Min(1) @Max(366) Integer duracaoDias, @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer=3,fraction=2) BigDecimal descontoPercentual, @NotNull Boolean ativo) {
    }
    public record Assinatura(@NotNull @Positive Long usuarioId, @NotNull @Positive Long planoId, @NotNull LocalDate dataInicio, @NotBlank @Pattern(regexp="ATIVA|CANCELADA") String status) {
    }
}
