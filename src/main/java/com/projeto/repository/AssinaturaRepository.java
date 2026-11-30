package com.projeto.repository;
import com.projeto.model.Assinatura;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface AssinaturaRepository extends JpaRepository<Assinatura,Long> {
    boolean existsByUsuarioId(Long id);
    boolean existsByPlanoId(Long id);
    java.util.List<Assinatura> findByUsuarioId(Long id);
}
