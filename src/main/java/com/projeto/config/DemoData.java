package com.projeto.config;
import org.springframework.stereotype.Component;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.transaction.annotation.Transactional;
import com.projeto.model.*;
import com.projeto.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import java.math.BigDecimal;
import java.time.*;
@Component @ConditionalOnProperty(name="app.seed-demo",havingValue="true") public class DemoData implements CommandLineRunner {
    private final UsuarioRepository users;
    private final PermissaoRepository roles;
    private final QuadraRepository courts;
    private final PlanoRepository plans;
    private final AssinaturaRepository subs;
    private final AgendamentoRepository bookings;
    private final PasswordEncoder encoder;
    public DemoData(UsuarioRepository u,PermissaoRepository r,QuadraRepository q,PlanoRepository p,AssinaturaRepository s,AgendamentoRepository a,PasswordEncoder e) {
        users=u;
        roles=r;
        courts=q;
        plans=p;
        subs=s;
        bookings=a;
        encoder=e;
    }
    @Override @Transactional public void run(String... args) {
        var adminRole=roles.findByNome("ADMIN").orElseGet(()->role("ADMIN","Administração completa"));
        var userRole=roles.findByNome("USER").orElseGet(()->role("USER","Reserva de quadras e consulta de planos"));
        if(users.count()!=0)return;
        var admin=user("Administrador","admin","admin@quadras.com.br","admin123",Set.of(adminRole,userRole));
        var joao=user("João Silva","joao","joao@email.com","senha123",Set.of(userRole));
        var q=court("Quadra Futsal Principal","FUTSAL","Piso oficial, cobertura e iluminação para o seu jogo.","120.00","DISPONIVEL");
        court("Campo Society 1","SOCIETY","Grama sintética para reunir a turma.","180.00","DISPONIVEL");
        court("Quadra de Tênis A","TENIS","Quadra rápida com iluminação noturna.","90.00","MANUTENCAO");
        var plano=new Plano();
        plano.setNome("Mensal da turma");
        plano.setDescricao("30 dias para jogar mais, com 10% de desconto em cada reserva.");
        plano.setPreco(new BigDecimal("79.90"));
        plano.setDuracaoDias(30);
        plano.setDescontoPercentual(new BigDecimal("10"));
        plano.setAtivo(true);
        plans.save(plano);
        var a=new Assinatura();
        a.setUsuario(joao);
        a.setPlano(plano);
        a.setDataInicio(LocalDate.now());
        a.setDataFim(LocalDate.now().plusDays(29));
        a.setStatus("ATIVA");
        a.setValorContratado(plano.getPreco());
        a.setDescontoContratado(plano.getDescontoPercentual());
        subs.save(a);
        var b=new Agendamento();
        b.setUsuario(joao);
        b.setQuadra(q);
        b.setDataAgendamento(LocalDate.now().plusDays(1));
        b.setHoraInicio(LocalTime.of(18,0));
        b.setHoraFim(LocalTime.of(19,0));
        b.setStatus("CONFIRMADO");
        b.setObservacoes("Jogo entre amigos");
        b.setValorTotal(new BigDecimal("108.00"));
        bookings.save(b);
    }
    private Permissao role(String name,String description) {
        var r=new Permissao();
        r.setNome(name);
        r.setDescricao(description);
        return roles.save(r);
    }
    private Usuario user(String name,String username,String email,String password,Set<Permissao> permissions) {
        var u=new Usuario();
        u.setNome(name);
        u.setUsername(username);
        u.setEmail(email);
        u.setSenha(encoder.encode(password));
        u.setTelefone("(62) 99999-0000");
        u.setPermissoes(permissions);
        return users.save(u);
    }
    private Quadra court(String name,String type,String description,String price,String status) {
        var q=new Quadra();
        q.setNome(name);
        q.setTipo(type);
        q.setDescricao(description);
        q.setPrecoHora(new BigDecimal(price));
        q.setStatus(status);
        return courts.save(q);
    }
}
