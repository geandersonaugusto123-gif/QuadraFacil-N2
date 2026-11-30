package com.projeto;
import com.projeto.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
class JwtServiceTest {
    private static final String SECRET="segredo-de-teste-com-mais-de-32-bytes-aleatorios";
    private final ObjectMapper json=new ObjectMapper();
    private final JwtService jwt=new JwtService(SECRET,json);
    @Test void emiteTokenEValidaAssinatura() {
        String token=jwt.emitir(42L);
        assertEquals(3,token.split("\\.").length);
        assertEquals(42L,jwt.validar(token));
        String[] parts=token.split("\\.");
        assertThrows(IllegalArgumentException.class,()->jwt.validar(parts[0]+"."+parts[1]+".AAAA"));
    }
    @Test void rejeitaExpiradoMesmoComAssinaturaValida() throws Exception {
        assertThrows(IllegalArgumentException.class,()->jwt.validar(token("HS256",Instant.now().getEpochSecond()-1)));
    }
    @Test void rejeitaTrocaDeAlgoritmoMesmoComAssinaturaValida() throws Exception {
        assertThrows(IllegalArgumentException.class,()->jwt.validar(token("none",Instant.now().getEpochSecond()+3600)));
    }
    @Test void rejeitaChaveFraca() {
        assertThrows(IllegalArgumentException.class,()->new JwtService("curta",json));
    }
    private String token(String alg,long exp) throws Exception {
        var b64=Base64.getUrlEncoder().withoutPadding();
        String content=b64.encodeToString(json.writeValueAsBytes(Map.of("alg",alg,"typ","JWT")))+"." +b64.encodeToString(json.writeValueAsBytes(Map.of("iss","quadrafacil","sub","42","iat",Instant.now().getEpochSecond()-100,"exp",exp)));
        Mac mac=Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
        return content+"."+b64.encodeToString(mac.doFinal(content.getBytes(StandardCharsets.US_ASCII)));
    }
}
