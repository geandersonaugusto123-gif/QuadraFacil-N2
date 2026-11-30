package com.projeto.service;
import com.projeto.model.Plano;
import com.projeto.repository.*;
import com.projeto.dto.Requests;
import com.projeto.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @Transactional public class PlanoService {
    private final PlanoRepository repo;
    private final AssinaturaRepository assinaturas;
    public PlanoService(PlanoRepository r,AssinaturaRepository a) {
        repo=r;
        assinaturas=a;
    }
    public List<Plano> listar() {
        return repo.findAll();
    }
    public Plano buscar(Long id) {
        return repo.findById(id).orElseThrow(BusinessException::notFound);
    }
    public Plano salvar(Long id,Requests.Plano d) {
        var p=id==null?new Plano():buscar(id);
        if(repo.existsByNomeIgnoreCaseAndIdNot(d.nome().trim(),id==null?-1L:id))throw BusinessException.conflict("Já existe um plano com esse nome.");
        p.setNome(d.nome().trim());
        p.setDescricao(d.descricao());
        p.setPreco(d.preco());
        p.setDuracaoDias(d.duracaoDias());
        p.setDescontoPercentual(d.descontoPercentual());
        p.setAtivo(d.ativo());
        return repo.save(p);
    }
    public void excluir(Long id) {
        var p=buscar(id);
        if(assinaturas.existsByPlanoId(id))throw BusinessException.conflict("Plano possui assinaturas. Desative-o para impedir novas contratações.");
        repo.delete(p);
    }
}
