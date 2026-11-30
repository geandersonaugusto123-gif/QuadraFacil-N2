package com.projeto.service;
import com.projeto.model.Permissao;
import com.projeto.repository.*;
import com.projeto.dto.Requests;
import com.projeto.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @Transactional public class PermissaoService {
    private final PermissaoRepository repo;
    private final UsuarioRepository usuarios;
    public PermissaoService(PermissaoRepository r,UsuarioRepository u) {
        repo=r;
        usuarios=u;
    }
    public List<Permissao> listar() {
        return repo.findAll();
    }
    public Permissao buscar(Long id) {
        return repo.findById(id).orElseThrow(BusinessException::notFound);
    }
    public Permissao salvar(Long id,Requests.Permissao d) {
        var p=id==null?new Permissao():buscar(id);
        if(id!=null&&Set.of("ADMIN","USER").contains(p.getNome())&&!p.getNome().equals(d.nome()))throw BusinessException.conflict("Não é possível renomear perfis do sistema.");
        if(repo.existsByNomeIgnoreCase(d.nome())&&(id==null||!p.getNome().equalsIgnoreCase(d.nome())))throw BusinessException.conflict("Permissão já cadastrada.");
        p.setNome(d.nome());
        p.setDescricao(d.descricao().trim());
        return repo.save(p);
    }
    public void excluir(Long id) {
        var p=buscar(id);
        if(Set.of("ADMIN","USER").contains(p.getNome())||usuarios.existsByPermissoesId(id))throw BusinessException.conflict("Perfil do sistema ou em uso não pode ser excluído.");
        repo.delete(p);
    }
}
