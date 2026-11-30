package com.projeto.repository;
import com.projeto.model.Agendamento;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface AgendamentoRepository extends JpaRepository<Agendamento,Long> {
    boolean existsByUsuarioId(Long id);
    boolean existsByQuadraId(Long id);
    java.util.List<Agendamento> findByUsuarioIdOrderByDataAgendamentoDesc(Long id);
    java.util.List<Agendamento> findByQuadraIdAndDataAgendamento(Long id, java.time.LocalDate data);
}
