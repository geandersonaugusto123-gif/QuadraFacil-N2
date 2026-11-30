package com.projeto.repository;
import com.projeto.model.Quadra;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface QuadraRepository extends JpaRepository<Quadra,Long> {
    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE) @Query("select q from Quadra q where q.id=:id") java.util.Optional<Quadra> buscarComBloqueio(@Param("id") Long id);
}
