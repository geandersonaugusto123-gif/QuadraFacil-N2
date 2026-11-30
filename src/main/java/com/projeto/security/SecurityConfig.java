package com.projeto.security;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import java.util.List;
@Configuration @EnableMethodSecurity public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean SecurityFilterChain filterChain(HttpSecurity http,JwtService jwt,com.projeto.repository.UsuarioRepository usuarios)throws Exception {
        return http.csrf(c->c.disable()).cors(c-> {
        }
        ) .sessionManagement(c->c.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) .authorizeHttpRequests(a->a.requestMatchers("/api/auth/login","/api/auth/cadastro","/uploads/**","/error").permitAll().anyRequest().authenticated()) .addFilterBefore(new JwtFilter(jwt,usuarios),UsernamePasswordAuthenticationFilter.class) .exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)-> {
            res.setStatus(401);res.setContentType("application/json;charset=UTF-8");res.getWriter().write("{\"message\":\"Entre na sua conta para continuar.\"}");
        }
        ).accessDeniedHandler((req,res,ex)-> {
            res.setStatus(403);res.setContentType("application/json;charset=UTF-8");res.getWriter().write("{\"message\":\"Acesso não permitido.\"}");
        }
        )) .build();
    }
    @Bean CorsConfigurationSource cors(@Value("${app.cors-origin}") String origin) {
        var c=new CorsConfiguration();
        c.setAllowedOrigins(List.of(origin));
        c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization","Content-Type"));
        var s=new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**",c);
        return s;
    }
}
