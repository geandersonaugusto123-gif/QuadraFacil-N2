package com.projeto.repository;
import com.projeto.model.Usuario;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface UsuarioRepository extends JpaRepository<Usuario,Long> {
    java.util.Optional<Usuario> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCaseAndIdNot(String username, Long id);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByPermissoesId(Long id);
    long countByPermissoesNome(String nome);
    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE) @Query("select u from Usuario u where u.id=:id") java.util.Optional<Usuario> buscarComBloqueio(@Param("id") Long id);
}
