package com.projeto.security;
import org.springframework.stereotype.Component;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
@Component public class CurrentUser {
    public Long id() {
        return (Long)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
    public boolean admin() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN"));
    }
    public void requireOwner(Long id) {
        if(!admin()&&!id().equals(id))throw new AccessDeniedException("Registro de outro usuário.");
    }
}
