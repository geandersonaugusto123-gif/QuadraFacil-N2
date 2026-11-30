package com.projeto.service;
import com.projeto.model.*;
import com.projeto.repository.*;
import com.projeto.dto.Requests;
import com.projeto.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
@Service @Transactional public class UsuarioService {
    private final UsuarioRepository repo;
    private final PermissaoRepository permissoes;
    private final AgendamentoRepository agendamentos;
    private final AssinaturaRepository assinaturas;
    private final PasswordEncoder encoder;
    public UsuarioService(UsuarioRepository r, PermissaoRepository p, AgendamentoRepository a, AssinaturaRepository s, PasswordEncoder e) {
        repo=r;
        permissoes=p;
        agendamentos=a;
        assinaturas=s;
        encoder=e;
    }
    public List<Usuario> listar() {
        return repo.findAll();
    }
    public Usuario buscar(Long id) {
        return repo.findById(id).orElseThrow(BusinessException::notFound);
    }
    public Usuario salvar(Long id, Requests.Usuario d) {
        Usuario u=id==null?new Usuario():buscar(id);
        Long ignored=id==null?-1L:id;
        String username=d.username().trim().toLowerCase(Locale.ROOT), email=d.email().trim().toLowerCase(Locale.ROOT);
        if(repo.existsByUsernameIgnoreCaseAndIdNot(username,ignored)||repo.existsByEmailIgnoreCaseAndIdNot(email,ignored))throw BusinessException.conflict("Nome de usuário ou e-mail já cadastrado.");
        var roles=new HashSet<>(permissoes.findAllById(d.permissaoIds()));
        if(roles.size()!=d.permissaoIds().size())throw BusinessException.invalid("Permissão inexistente.");
        if(id!=null&&isAdmin(u)&&roles.stream().noneMatch(p->p.getNome().equals("ADMIN"))&&repo.countByPermissoesNome("ADMIN")<=1)throw BusinessException.conflict("Mantenha pelo menos um administrador.");
        if(id==null&&(d.senha()==null||d.senha().isBlank()))throw BusinessException.invalid("Informe uma senha com pelo menos 6 caracteres.");
        if(d.senha()!=null&&!d.senha().isEmpty()) {
            if(d.senha().length()<6||d.senha().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw BusinessException.invalid("A senha precisa ter pelo menos 6 caracteres e no máximo 72 bytes.");
            u.setSenha(encoder.encode(d.senha()));
        }
        u.setNome(d.nome().trim());
        u.setUsername(username);
        u.setEmail(email);
        u.setTelefone(d.telefone());
        u.setPermissoes(roles);
        return repo.save(u);
    }
    public Usuario cadastrar(Requests.Cadastro d) {
        var role=permissoes.findByNome("USER").orElseThrow(()->BusinessException.invalid("Perfil USER ainda não configurado."));
        return salvar(null,new Requests.Usuario(d.nome(),d.username(),d.email(),d.senha(),d.telefone(),Set.of(role.getId())));
    }
    public void excluir(Long id) {
        var u=buscar(id);
        if(isAdmin(u)&&repo.countByPermissoesNome("ADMIN")<=1)throw BusinessException.conflict("O último administrador não pode ser excluído.");
        if(agendamentos.existsByUsuarioId(id)||assinaturas.existsByUsuarioId(id))throw BusinessException.conflict("Usuário possui reservas ou assinaturas vinculadas.");
        repo.delete(u);
    }
    private boolean isAdmin(Usuario u) {
        return u.getPermissoes().stream().anyMatch(p->p.getNome().equals("ADMIN"));
    }
}
