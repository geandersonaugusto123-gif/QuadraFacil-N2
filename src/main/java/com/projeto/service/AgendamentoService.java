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
import java.math.*;
@Service @Transactional public class AgendamentoService {
    private final AgendamentoRepository repo;
    private final QuadraRepository quadras;
    private final UsuarioRepository usuarios;
    private final AssinaturaRepository assinaturas;
    private final CurrentUser current;
    public AgendamentoService(AgendamentoRepository r,QuadraRepository q,UsuarioRepository u,AssinaturaRepository a,CurrentUser c) {
        repo=r;
        quadras=q;
        usuarios=u;
        assinaturas=a;
        current=c;
    }
    public List<Agendamento> listar() {
        return current.admin()?repo.findAll():repo.findByUsuarioIdOrderByDataAgendamentoDesc(current.id());
    }
    public Agendamento buscar(Long id) {
        var a=repo.findById(id).orElseThrow(BusinessException::notFound);
        current.requireOwner(a.getUsuario().getId());
        return a;
    }
    public Agendamento salvar(Long id,Requests.Agendamento d) {
        current.requireOwner(d.usuarioId());
        var a=id==null?new Agendamento():buscar(id);
        if(!current.admin()&&!Set.of("PENDENTE","CANCELADO").contains(d.status()))throw BusinessException.invalid("A confirmação e finalização são feitas pela administração.");
        if(d.horaInicio().getSecond()!=0||d.horaFim().getSecond()!=0||d.horaInicio().getNano()!=0||d.horaFim().getNano()!=0)throw BusinessException.invalid("Informe horários com precisão de minutos, sem segundos.");
        if(d.horaFim().compareTo(d.horaInicio())<=0||d.horaInicio().isBefore(LocalTime.of(8,0))||d.horaFim().isAfter(LocalTime.of(22,0)))throw BusinessException.invalid("O término deve ser após o início, entre 08:00 e 22:00.");
        if(!LocalDateTime.of(d.dataAgendamento(),d.horaInicio()).isAfter(LocalDateTime.now(ZoneId.of("America/Sao_Paulo"))))throw BusinessException.invalid("Escolha uma data e hora futuras.");
        var q=quadras.buscarComBloqueio(d.quadraId()).orElseThrow(BusinessException::notFound);
        var u=usuarios.findById(d.usuarioId()).orElseThrow(BusinessException::notFound);
        if(!d.status().equals("CANCELADO")) {
            if(!q.getStatus().equals("DISPONIVEL"))throw BusinessException.conflict("A quadra está indisponível ou em manutenção.");
            if(repo.findByQuadraIdAndDataAgendamento(q.getId(),d.dataAgendamento()).stream().anyMatch(s->!s.getId().equals(id)&&!s.getStatus().equals("CANCELADO")&&s.getHoraInicio().isBefore(d.horaFim())&&s.getHoraFim().isAfter(d.horaInicio())))throw BusinessException.conflict("Já existe uma reserva nesse horário para esta quadra.");
        }
        BigDecimal desconto=assinaturas.findByUsuarioId(u.getId()).stream().filter(s->s.getStatus().equals("ATIVA")&&!s.getDataInicio().isAfter(d.dataAgendamento())&&!s.getDataFim().isBefore(d.dataAgendamento())).map(Assinatura::getDescontoContratado).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal horas=BigDecimal.valueOf(Duration.between(d.horaInicio(),d.horaFim()).toMinutes()).divide(BigDecimal.valueOf(60),8,RoundingMode.HALF_UP);
        a.setUsuario(u);
        a.setQuadra(q);
        a.setDataAgendamento(d.dataAgendamento());
        a.setHoraInicio(d.horaInicio());
        a.setHoraFim(d.horaFim());
        a.setStatus(d.status());
        a.setObservacoes(d.observacoes());
        a.setValorTotal(q.getPrecoHora().multiply(horas).multiply(BigDecimal.ONE.subtract(desconto.movePointLeft(2))).setScale(2,RoundingMode.HALF_UP));
        return repo.save(a);
    }
    public Agendamento cancelar(Long id) {
        var a=buscar(id);
        a.setStatus("CANCELADO");
        return repo.save(a);
    }
    public void excluir(Long id) {
        repo.delete(buscar(id));
    }
    public record Horario(LocalTime inicio,LocalTime fim) {
    }
    public List<Horario> disponiveis(Long quadraId,LocalDate data) {
        var q=quadras.findById(quadraId).orElseThrow(BusinessException::notFound);
        if(data.isBefore(LocalDate.now(ZoneId.of("America/Sao_Paulo"))))throw BusinessException.invalid("Escolha hoje ou uma data futura.");
        if(!q.getStatus().equals("DISPONIVEL"))return List.of();
        var reservas=repo.findByQuadraIdAndDataAgendamento(quadraId,data);
        List<Horario> livres=new ArrayList<>();
        for(int h=8;h<22;h++) {
            var inicio=LocalTime.of(h,0);
            var fim=inicio.plusHours(1);
            if(LocalDateTime.of(data,inicio).isAfter(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")))&&reservas.stream().noneMatch(s->!s.getStatus().equals("CANCELADO")&&s.getHoraInicio().isBefore(fim)&&s.getHoraFim().isAfter(inicio)))livres.add(new Horario(inicio,fim));
        }
        return livres;
    }
}
