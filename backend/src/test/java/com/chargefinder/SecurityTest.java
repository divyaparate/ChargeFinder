package com.chargefinder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import com.chargefinder.service.ChargeService;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:cf_sec;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","app.seed-demo=true"})
@AutoConfigureMockMvc
class SecurityTest {
 @Autowired MockMvc mvc;@Autowired ChargeService service;
 @Test void publicProtectedAndRoleRoutes()throws Exception{
  mvc.perform(get("/api/public/stations")).andExpect(status().isOk());
  mvc.perform(get("/api/user/bookings")).andExpect(status().isUnauthorized());
  String token=service.login(Map.of("email","user@chargefinder.example","password","Charge@123")).get("token").toString();
  mvc.perform(get("/api/user/bookings").header("Authorization","Bearer "+token)).andExpect(status().isOk());
  mvc.perform(get("/api/admin/accounts").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
  mvc.perform(get("/api/owner/stations").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
 }
}
