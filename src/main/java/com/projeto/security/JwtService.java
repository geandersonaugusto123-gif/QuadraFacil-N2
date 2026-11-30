package com.projeto.security;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
/** JWT/JWS compacto, com algoritmo fixo HS256 e validade de uma hora. */
@Service public class JwtService {
    private final byte[] key;
    private final ObjectMapper mapper;
    private static final Base64.Encoder ENCODER=Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER=Base64.getUrlDecoder();
    public JwtService(@Value("${app.jwt-secret}") String secret,ObjectMapper mapper) {
        this.mapper=mapper;
        if(secret.isBlank()) {
            key=new byte[32];
            new SecureRandom().nextBytes(key);
        }
        else {
            key=secret.getBytes(StandardCharsets.UTF_8);
            if(key.length<32)throw new IllegalArgumentException("JWT_SECRET precisa de pelo menos 32 bytes.");
        }
    }
    public String emitir(Long id) {
        try {
            long now=Instant.now().getEpochSecond();
            String header=ENCODER.encodeToString(mapper.writeValueAsBytes(Map.of("alg","HS256","typ","JWT")));
            String payload=ENCODER.encodeToString(mapper.writeValueAsBytes(Map.of("iss","quadrafacil","sub",id.toString(),"iat",now,"exp",now+3600)));
            String content=header+"."+payload;
            return content+"."+ENCODER.encodeToString(assinar(content));
        }
        catch(Exception e) {
            throw new IllegalStateException("Não foi possível criar a sessão.",e);
        }
    }
    public Long validar(String token) {
        try {
            if(token.length()>4096)throw new IllegalArgumentException();
            String[] parts=token.split("\\.",-1);
            if(parts.length!=3||!MessageDigest.isEqual(assinar(parts[0]+"."+parts[1]),DECODER.decode(parts[2])))throw new IllegalArgumentException();
            var header=mapper.readTree(DECODER.decode(parts[0]));
            var payload=mapper.readTree(DECODER.decode(parts[1]));
            long now=Instant.now().getEpochSecond();
            if(!"HS256".equals(header.path("alg").asText())||!"JWT".equals(header.path("typ").asText())||!"quadrafacil".equals(payload.path("iss").asText())||!payload.path("exp").isIntegralNumber()||!payload.path("iat").isIntegralNumber()||payload.path("exp").asLong()<=now||payload.path("iat").asLong()>now+30)throw new IllegalArgumentException();
            long id=Long.parseLong(payload.path("sub").asText());
            if(id<=0)throw new IllegalArgumentException();
            return id;
        }
        catch(Exception e) {
            throw new IllegalArgumentException("Token inválido ou expirado.");
        }
    }
    private byte[] assinar(String value)throws Exception {
        Mac mac=Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key,"HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.US_ASCII));
    }
}
