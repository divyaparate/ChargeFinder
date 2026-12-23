package com.chargefinder.security;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
@Component
public class Jwt {
 private final byte[] secret; private final ObjectMapper mapper;
 public Jwt(@Value("${app.jwt-secret}") String key,ObjectMapper mapper) {
  if(key.length()<32) throw new IllegalArgumentException("JWT_SECRET must be at least 32 characters");
  secret=key.getBytes(StandardCharsets.UTF_8);this.mapper=mapper;
 }
 private String enc(byte[] a){return Base64.getUrlEncoder().withoutPadding().encodeToString(a);}
 private byte[] dec(String s){return Base64.getUrlDecoder().decode(s);}
 private byte[] sign(String input) throws Exception {Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret,"HmacSHA256"));return mac.doFinal(input.getBytes(StandardCharsets.US_ASCII));}
 public String issue(String email){try{
  String body=enc(mapper.writeValueAsBytes(Map.of("alg","HS256","typ","JWT")))+"."+enc(mapper.writeValueAsBytes(Map.of("sub",email,"exp",Instant.now().plusSeconds(28800).getEpochSecond())));
  return body+"."+enc(sign(body));
 }catch(Exception ex){throw new IllegalStateException(ex);}}
 public String verify(String token){try{
  String[] p=token.split("\\.",-1);if(p.length!=3||!MessageDigest.isEqual(sign(p[0]+"."+p[1]),dec(p[2])))return null;
  var h=mapper.readTree(dec(p[0]));var b=mapper.readTree(dec(p[1]));
  if(!"HS256".equals(h.path("alg").asText())||b.path("exp").asLong()<=Instant.now().getEpochSecond())return null;
  return b.path("sub").asText(null);
 }catch(Exception e){return null;}}
}
