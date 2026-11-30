package com.projeto.controller;
import com.projeto.model.Permissao;
import com.projeto.service.PermissaoService;
import com.projeto.dto.Requests;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;
@RestController @RequestMapping("/api/permissoes") @CrossOrigin(origins="${app.cors-origin}") public class PermissaoController {
    private final PermissaoService service;
    public PermissaoController(PermissaoService s) {
        service=s;
    }
    @GetMapping @PreAuthorize("hasRole('ADMIN')") public List<Permissao> listar() {
        return service.listar();
    }
    @GetMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Permissao buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
    @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED) public Permissao criar(@Valid @RequestBody Requests.Permissao d) {
        return service.salvar(null,d);
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Permissao atualizar(@PathVariable Long id,@Valid @RequestBody Requests.Permissao d) {
        return service.salvar(id,d);
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
