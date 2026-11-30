package com.projeto.controller;
import com.projeto.model.Plano;
import com.projeto.service.PlanoService;
import com.projeto.dto.Requests;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;
@RestController @RequestMapping("/api/planos") @CrossOrigin(origins="${app.cors-origin}") public class PlanoController {
    private final PlanoService service;
    public PlanoController(PlanoService s) {
        service=s;
    }
    @GetMapping public List<Plano> listar() {
        return service.listar();
    }
    @GetMapping("/{id}") public Plano buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
    @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED) public Plano criar(@Valid @RequestBody Requests.Plano d) {
        return service.salvar(null,d);
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Plano atualizar(@PathVariable Long id,@Valid @RequestBody Requests.Plano d) {
        return service.salvar(id,d);
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
