package com.chargefinder.security;
import com.chargefinder.model.Account;
import jakarta.persistence.EntityManager;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.*;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean SecurityFilterChain security(HttpSecurity http,Jwt jwt,EntityManager em,@Value("${app.origins}") String origins) throws Exception {
  CorsConfiguration cors=new CorsConfiguration();cors.setAllowedOrigins(Arrays.asList(origins.split(",")));cors.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));cors.setAllowedHeaders(List.of("Authorization","Content-Type"));
  UrlBasedCorsConfigurationSource src=new UrlBasedCorsConfigurationSource();src.registerCorsConfiguration("/**",cors);
  OncePerRequestFilter filter=new OncePerRequestFilter(){
   protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
    String header=request.getHeader("Authorization");
    if(header!=null&&header.startsWith("Bearer ")){
     String email=jwt.verify(header.substring(7));
     if(email!=null){List<Account> matches=em.createQuery("select a from Account a where a.email=:e and a.active=true",Account.class).setParameter("e",email).getResultList();
      if(!matches.isEmpty()){Account a=matches.getFirst();SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(a.email,null,List.of(new SimpleGrantedAuthority("ROLE_"+a.role))));}
     }
    }
    chain.doFilter(request,response);
   }
  };
  return http.csrf(c->c.disable()).cors(c->c.configurationSource(src)).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .exceptionHandling(e->e.authenticationEntryPoint((q,r,x)->{r.setStatus(401);r.setContentType("application/json");r.getWriter().write("{\"message\":\"Please sign in again.\"}");}).accessDeniedHandler((q,r,x)->{r.setStatus(403);r.setContentType("application/json");r.getWriter().write("{\"message\":\"Access denied.\"}");}))
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**","/api/public/**").permitAll().requestMatchers("/api/admin/**").hasRole("ADMIN").requestMatchers("/api/owner/**").hasRole("OWNER").requestMatchers("/api/user/**").hasRole("USER").requestMatchers("/api/me","/api/notices/**").authenticated().anyRequest().denyAll())
   .addFilterBefore(filter,UsernamePasswordAuthenticationFilter.class).build();
 }
}
