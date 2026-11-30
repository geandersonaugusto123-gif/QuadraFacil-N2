package com.projeto.controller;
import com.projeto.dto.Requests;
import com.projeto.model.Usuario;
import com.projeto.repository.UsuarioRepository;
import com.projeto.service.UsuarioService;
import com.projeto.security.*;
import com.projeto.exception.BusinessException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
@RestController @RequestMapping("/api/auth") @CrossOrigin(origins="${app.cors-origin}") public class AuthController {
    private final UsuarioRepository repo;
    private final UsuarioService service;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final CurrentUser current;
    public AuthController(UsuarioRepository r,UsuarioService s,PasswordEncoder e,JwtService j,CurrentUser c) {
        repo=r;
        service=s;
        encoder=e;
        jwt=j;
        current=c;
    }
    public record LoginResponse(String token,Usuario usuario,long expiresIn) {
    }
    @PostMapping("/login") public LoginResponse login(@Valid @RequestBody Requests.Login d) {
        var u=repo.findByUsernameIgnoreCase(d.username().trim()).orElseThrow(()->new BusinessException(HttpStatus.UNAUTHORIZED,"Usuário ou senha incorretos."));
        if(!encoder.matches(d.senha(),u.getSenha()))throw new BusinessException(HttpStatus.UNAUTHORIZED,"Usuário ou senha incorretos.");
        return new LoginResponse(jwt.emitir(u.getId()),u,3600);
    }
    @PostMapping("/cadastro") @ResponseStatus(HttpStatus.CREATED) public Usuario cadastro(@Valid @RequestBody Requests.Cadastro d) {
        return service.cadastrar(d);
    }
    @GetMapping("/me") public Usuario me() {
        return service.buscar(current.id());
    }
}
