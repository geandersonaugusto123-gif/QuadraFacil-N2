package com.projeto.security;
import com.projeto.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UsuarioRepository usuarios;
    public JwtFilter(JwtService j,UsuarioRepository u) {
        jwt=j;
        usuarios=u;
    }
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException {
        String header=req.getHeader("Authorization");
        if(header!=null&&header.startsWith("Bearer ")) {
            try {
                Long id=jwt.validar(header.substring(7));
                var user=usuarios.findById(id).orElseThrow(()->new IllegalArgumentException());
                var authorities=user.getPermissoes().stream().map(p->new SimpleGrantedAuthority("ROLE_"+p.getNome())).toList();
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(id,null,authorities));
            }
            catch(IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
                res.setStatus(401);
                res.setContentType("application/json;charset=UTF-8");
                res.getWriter().write("{\"message\":\"Sessão inválida ou expirada. Entre novamente.\"}");
                return;
            }
        }
        chain.doFilter(req,res);
    }
}
