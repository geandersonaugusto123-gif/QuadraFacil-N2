package com.projeto.controller;
import com.projeto.model.Agendamento;
import com.projeto.service.AgendamentoService;
import com.projeto.dto.Requests;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;
@RestController @RequestMapping("/api/agendamentos") @CrossOrigin(origins="${app.cors-origin}") public class AgendamentoController {
    private final AgendamentoService service;
    public AgendamentoController(AgendamentoService s) {
        service=s;
    }
    @GetMapping public List<Agendamento> listar() {
        return service.listar();
    }
    @GetMapping("/{id}") public Agendamento buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Agendamento criar(@Valid @RequestBody Requests.Agendamento d) {
        return service.salvar(null,d);
    }
    @PutMapping("/{id}") public Agendamento atualizar(@PathVariable Long id,@Valid @RequestBody Requests.Agendamento d) {
        return service.salvar(id,d);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
    @GetMapping("/disponiveis") public java.util.List<AgendamentoService.Horario> horarios(@RequestParam Long quadraId,@RequestParam java.time.LocalDate data) {
        return service.disponiveis(quadraId,data);
    }
    @PutMapping("/{id}/cancelar") public Agendamento cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }
}
