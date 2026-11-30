package com.projeto.controller;
import com.projeto.model.Quadra;
import com.projeto.service.QuadraService;
import com.projeto.dto.Requests;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;
@RestController @RequestMapping("/api/quadras") @CrossOrigin(origins="${app.cors-origin}") public class QuadraController {
    private final QuadraService service;
    private final com.projeto.service.UploadService uploads;
    public QuadraController(QuadraService s,com.projeto.service.UploadService u) {
        service=s;
        uploads=u;
    }
    @GetMapping public List<Quadra> listar() {
        return service.listar();
    }
    @GetMapping("/{id}") public Quadra buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
    @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED) public Quadra criar(@Valid @RequestBody Requests.Quadra d) {
        return service.salvar(null,d);
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Quadra atualizar(@PathVariable Long id,@Valid @RequestBody Requests.Quadra d) {
        return service.salvar(id,d);
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
    @PostMapping(value="/{id}/imagem", consumes="multipart/form-data") @PreAuthorize("hasRole('ADMIN')") public Quadra imagem(@PathVariable Long id,@RequestParam("arquivo") org.springframework.web.multipart.MultipartFile arquivo) throws java.io.IOException {
        service.buscar(id);
        return service.imagem(id,uploads.salvar(arquivo));
    }
}
