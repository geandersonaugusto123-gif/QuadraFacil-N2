package com.projeto.controller;
import com.projeto.model.Assinatura;
import com.projeto.service.AssinaturaService;
import com.projeto.dto.Requests;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;
@RestController @RequestMapping("/api/assinaturas") @CrossOrigin(origins="${app.cors-origin}") public class AssinaturaController {
    private final AssinaturaService service;
    public AssinaturaController(AssinaturaService s) {
        service=s;
    }
    @GetMapping public List<Assinatura> listar() {
        return service.listar();
    }
    @GetMapping("/{id}") public Assinatura buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
    @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED) public Assinatura criar(@Valid @RequestBody Requests.Assinatura d) {
        return service.salvar(null,d);
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Assinatura atualizar(@PathVariable Long id,@Valid @RequestBody Requests.Assinatura d) {
        return service.salvar(id,d);
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
