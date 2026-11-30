package com.projeto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties= {
    "spring.datasource.url=jdbc:h2:mem:quadrafacil-test;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop", "app.jwt-secret=chave-de-teste-com-mais-de-trinta-e-dois-bytes", "app.upload-dir=target/test-uploads"
}
) @AutoConfigureMockMvc @Transactional class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    String login(String username,String password) throws Exception {
        var result=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON) .content(json.writeValueAsString(Map.of("username",username,"senha",password)))) .andExpect(status().isOk()).andExpect(jsonPath("$.usuario.senha").doesNotExist()) .andReturn();
        return "Bearer "+json.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
    String admin() throws Exception {
        return login("admin","admin123");
    }
    Long criarPlano(String token,String nome) throws Exception {
        var result=mvc.perform(post("/api/planos").header("Authorization",token) .contentType(MediaType.APPLICATION_JSON).content(plano(nome,30,20))) .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
    String plano(String nome,int dias,int desconto) throws Exception {
        return json.writeValueAsString(Map.of("nome",nome,"descricao","Plano de teste","preco",99.90, "duracaoDias",dias,"descontoPercentual",desconto,"ativo",true));
    }
    Long novoUsuario() throws Exception {
        var result=mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON) .content(json.writeValueAsString(Map.of("nome","Maria Teste","username","maria.teste", "email","maria.teste@example.com","senha","senha123","permissaoIds",new long[] {
            1
        }
        )))) .andExpect(status().isCreated()).andExpect(jsonPath("$.permissoes[0].nome").value("USER")) .andExpect(jsonPath("$.senha").doesNotExist()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
    String assinatura(Long user,Long plan,LocalDate inicio,String status) throws Exception {
        return json.writeValueAsString(Map.of("usuarioId",user,"planoId",plan,"dataInicio",inicio.toString(),"status",status));
    }
    String reserva(Long user,String inicio,String fim) throws Exception {
        return json.writeValueAsString(Map.of("usuarioId",user,"quadraId",1, "dataAgendamento",LocalDate.now().plusDays(2).toString(),"horaInicio",inicio, "horaFim",fim,"status","PENDENTE","observacoes","Jogo de teste"));
    }
    @Test void exigeLoginERejeitaTokenFalso() throws Exception {
        mvc.perform(get("/api/planos")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/planos").header("Authorization","Bearer falso.token.jwt")) .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON) .content("{\"username\":\"admin\",\"senha\":\"errada\"}")) .andExpect(status().isUnauthorized());
    }
    @Test void jogadorNaoAdministraNemVisualizaReservasAlheias() throws Exception {
        var token=login("joao","senha123");
        mvc.perform(get("/api/usuarios").header("Authorization",token)).andExpect(status().isForbidden());
        mvc.perform(post("/api/planos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(plano("Negado",30,10))).andExpect(status().isForbidden());
        mvc.perform(get("/api/agendamentos").header("Authorization",token)) .andExpect(status().isOk()).andExpect(jsonPath("$[0].usuario.username").value("joao"));
        mvc.perform(post("/api/agendamentos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(reserva(usuarios.findByUsernameIgnoreCase("admin").orElseThrow().getId(),"20:00","21:00"))) .andExpect(status().isForbidden());
    }
    @Test void cadastroPublicoNaoPermiteElevarPrivilegios() throws Exception {
        novoUsuario();
        mvc.perform(get("/api/usuarios").header("Authorization",login("maria.teste","senha123"))) .andExpect(status().isForbidden());
    }
    @Test void crudCompletoDePlanoEDuplicidade() throws Exception {
        var token=admin();
        var id=criarPlano(token,"Plano CRUD");
        mvc.perform(get("/api/planos/"+id).header("Authorization",token)) .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Plano CRUD"));
        mvc.perform(post("/api/planos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(plano("plano crud",30,20))).andExpect(status().isConflict());
        mvc.perform(put("/api/planos/"+id).header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(plano("Plano Editado",60,15))).andExpect(status().isOk()) .andExpect(jsonPath("$.duracaoDias").value(60));
        mvc.perform(delete("/api/planos/"+id).header("Authorization",token)).andExpect(status().isNoContent());
        mvc.perform(get("/api/planos/"+id).header("Authorization",token)).andExpect(status().isNotFound());
    }
    @Test void validaCamposDePlano() throws Exception {
        mvc.perform(post("/api/planos").header("Authorization",admin()).contentType(MediaType.APPLICATION_JSON) .content(plano("Inválido",0,110))).andExpect(status().isBadRequest()) .andExpect(jsonPath("$.errors.duracaoDias").exists()) .andExpect(jsonPath("$.errors.descontoPercentual").exists());
    }
    @Test void assinaturaCalculaTerminoBloqueiaSobreposicaoEVinculo() throws Exception {
        var token=admin();
        var plan=criarPlano(token,"Plano Assinatura");
        var user=novoUsuario();
        var inicio=LocalDate.now().plusDays(1);
        var response=mvc.perform(post("/api/assinaturas").header("Authorization",token) .contentType(MediaType.APPLICATION_JSON).content(assinatura(user,plan,inicio,"ATIVA"))) .andExpect(status().isCreated()).andExpect(jsonPath("$.dataFim").value(inicio.plusDays(29).toString())) .andExpect(jsonPath("$.valorContratado").value(99.90)).andReturn();
        long id=json.readTree(response.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(get("/api/assinaturas/"+id).header("Authorization",token)).andExpect(status().isOk());
        mvc.perform(post("/api/assinaturas").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(assinatura(user,plan,inicio.plusDays(10),"ATIVA"))).andExpect(status().isConflict());
        mvc.perform(delete("/api/planos/"+plan).header("Authorization",token)).andExpect(status().isConflict());
        mvc.perform(put("/api/assinaturas/"+id).header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(assinatura(user,plan,inicio,"CANCELADA"))).andExpect(status().isOk()) .andExpect(jsonPath("$.status").value("CANCELADA"));
        mvc.perform(delete("/api/assinaturas/"+id).header("Authorization",token)).andExpect(status().isNoContent());
        mvc.perform(get("/api/assinaturas/"+id).header("Authorization",token)).andExpect(status().isNotFound());
    }
    @Test void planoDesativadoNaoAceitaAssinatura() throws Exception {
        var token=admin();
        var plan=criarPlano(token,"Plano Inativo");
        var user=novoUsuario();
        String inativo=plano("Plano Inativo",30,20).replace("\"ativo\":true","\"ativo\":false");
        mvc.perform(put("/api/planos/"+plan).header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(inativo)).andExpect(status().isOk());
        mvc.perform(post("/api/assinaturas").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(assinatura(user,plan,LocalDate.now(),"ATIVA"))).andExpect(status().isConflict());
    }
    @Test void descontoEConflitoDeReservasECancelamento() throws Exception {
        var token=login("joao","senha123");
        long user=usuarios.findByUsernameIgnoreCase("joao").orElseThrow().getId();
        var response=mvc.perform(post("/api/agendamentos").header("Authorization",token) .contentType(MediaType.APPLICATION_JSON).content(reserva(user,"20:00","21:00"))) .andExpect(status().isCreated()).andExpect(jsonPath("$.valorTotal").value(108.00)).andReturn();
        long id=json.readTree(response.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(post("/api/agendamentos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(reserva(user,"20:30","21:30"))).andExpect(status().isConflict());
        mvc.perform(put("/api/agendamentos/"+id+"/cancelar").header("Authorization",token)) .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELADO"));
        mvc.perform(post("/api/agendamentos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(reserva(user,"20:30","21:30"))).andExpect(status().isCreated());
    }
    @Test void bloqueiaHorarioInvalidoEQuadraEmManutencao() throws Exception {
        var token=login("joao","senha123");
        long user=usuarios.findByUsernameIgnoreCase("joao").orElseThrow().getId();
        mvc.perform(post("/api/agendamentos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(reserva(user,"07:00","08:00"))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/agendamentos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(reserva(user,"20:00","19:00"))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/agendamentos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON) .content(reserva(user,"20:00","21:00").replace("\"quadraId\":1","\"quadraId\":3"))) .andExpect(status().isConflict());
    }
    @Test void outroJogadorNaoAcessaAssinaturaAlheia() throws Exception {
        novoUsuario();
        var token=login("maria.teste","senha123");
        mvc.perform(get("/api/assinaturas").header("Authorization",token)) .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get("/api/assinaturas/1").header("Authorization",token)).andExpect(status().isForbidden());
        mvc.perform(get("/api/agendamentos/1").header("Authorization",token)).andExpect(status().isForbidden());
    }
    @Test void naoExcluiUltimoAdminOuPerfilDoSistema() throws Exception {
        var token=admin();
        var id=usuarios.findByUsernameIgnoreCase("admin").orElseThrow().getId();
        mvc.perform(delete("/api/usuarios/"+id).header("Authorization",token)).andExpect(status().isConflict());
        mvc.perform(delete("/api/permissoes/1").header("Authorization",token)).andExpect(status().isConflict());
    }
    @Test void uploadValidaConteudoEGravaFoto() throws Exception {
        var token=admin();
        var fake=new org.springframework.mock.web.MockMultipartFile("arquivo","foto.png","image/png","isto não é uma imagem".getBytes());
        mvc.perform(multipart("/api/quadras/1/imagem").file(fake).header("Authorization",token)) .andExpect(status().isBadRequest());
        var bytes=new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(2,2,java.awt.image.BufferedImage.TYPE_INT_RGB),"png",bytes);
        var real=new org.springframework.mock.web.MockMultipartFile("arquivo","foto.png","image/png",bytes.toByteArray());
        mvc.perform(multipart("/api/quadras/1/imagem").file(real).header("Authorization",token)) .andExpect(status().isOk()).andExpect(jsonPath("$.imagemUrl").value(org.hamcrest.Matchers.startsWith("/uploads/")));
    }
}
