package com.projeto.service;
import com.projeto.model.*;
import com.projeto.repository.*;
import com.projeto.dto.Requests;
import com.projeto.exception.BusinessException;
import com.projeto.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.*;
@Service @Transactional public class AssinaturaService {
    private final AssinaturaRepository repo;
    private final PlanoRepository planos;
    private final UsuarioRepository usuarios;
    private final CurrentUser current;
    public AssinaturaService(AssinaturaRepository r,PlanoRepository p,UsuarioRepository u,CurrentUser c) {
        repo=r;
        planos=p;
        usuarios=u;
        current=c;
    }
    public List<Assinatura> listar() {
        return current.admin()?repo.findAll():repo.findByUsuarioId(current.id());
    }
    public Assinatura buscar(Long id) {
        var a=repo.findById(id).orElseThrow(BusinessException::notFound);
        current.requireOwner(a.getUsuario().getId());
        return a;
    }
    public Assinatura salvar(Long id,Requests.Assinatura d) {
        var a=id==null?new Assinatura():buscar(id);
        var u=usuarios.buscarComBloqueio(d.usuarioId()).orElseThrow(BusinessException::notFound);
        var p=planos.findById(d.planoId()).orElseThrow(BusinessException::notFound);
        if(!p.getAtivo()&&d.status().equals("ATIVA"))throw BusinessException.conflict("O plano está desativado.");
        boolean termosNovos=id==null||!a.getPlano().getId().equals(p.getId())||!a.getDataInicio().equals(d.dataInicio());
        if(termosNovos&&d.dataInicio().isBefore(LocalDate.now(ZoneId.of("America/Sao_Paulo"))))throw BusinessException.invalid("Uma nova contratação deve começar hoje ou no futuro.");
        var fim=termosNovos?d.dataInicio().plusDays(p.getDuracaoDias()-1L):a.getDataFim();
        boolean overlap=repo.findByUsuarioId(u.getId()).stream().anyMatch(s->!s.getId().equals(id)&&s.getStatus().equals("ATIVA")&&!s.getDataFim().isBefore(d.dataInicio())&&!s.getDataInicio().isAfter(fim));
        if(d.status().equals("ATIVA")&&overlap)throw BusinessException.conflict("O usuário já possui uma assinatura ativa nesse período.");
        a.setUsuario(u);
        a.setPlano(p);
        a.setDataInicio(d.dataInicio());
        a.setDataFim(fim);
        a.setStatus(d.status());
        if(termosNovos) {
            a.setValorContratado(p.getPreco());
            a.setDescontoContratado(p.getDescontoPercentual());
        }
        return repo.save(a);
    }
    public void excluir(Long id) {
        repo.delete(buscar(id));
    }
}
