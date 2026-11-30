package com.projeto.repository;
import com.projeto.model.Plano;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface PlanoRepository extends JpaRepository<Plano,Long> {
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
