package com.projeto.repository;
import com.projeto.model.Permissao;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface PermissaoRepository extends JpaRepository<Permissao,Long> {
    boolean existsByNomeIgnoreCase(String nome);
    java.util.Optional<Permissao> findByNome(String nome);
}
