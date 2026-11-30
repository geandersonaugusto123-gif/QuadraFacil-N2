package com.projeto.service;
import com.projeto.model.Quadra;
import com.projeto.repository.*;
import com.projeto.dto.Requests;
import com.projeto.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @Transactional public class QuadraService {
    private final QuadraRepository repo;
    private final AgendamentoRepository agendamentos;
    public QuadraService(QuadraRepository r,AgendamentoRepository a) {
        repo=r;
        agendamentos=a;
    }
    public List<Quadra> listar() {
        return repo.findAll();
    }
    public Quadra buscar(Long id) {
        return repo.findById(id).orElseThrow(BusinessException::notFound);
    }
    public Quadra salvar(Long id,Requests.Quadra d) {
        var q=id==null?new Quadra():buscar(id);
        q.setNome(d.nome().trim());
        q.setTipo(d.tipo());
        q.setDescricao(d.descricao());
        q.setPrecoHora(d.precoHora());
        q.setStatus(d.status());
        return repo.save(q);
    }
    public Quadra imagem(Long id,String url) {
        var q=buscar(id);
        q.setImagemUrl(url);
        return repo.save(q);
    }
    public void excluir(Long id) {
        var q=buscar(id);
        if(agendamentos.existsByQuadraId(id))throw BusinessException.conflict("Quadra possui reservas vinculadas.");
        repo.delete(q);
    }
}
