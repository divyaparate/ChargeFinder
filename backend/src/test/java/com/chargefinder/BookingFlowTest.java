package com.chargefinder;

import com.chargefinder.service.ChargeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:cf_test;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","app.seed-demo=true","app.mail-enabled=false"})
class BookingFlowTest {
 @Autowired ChargeService service;
 @Test @SuppressWarnings("unchecked") void reservePayCheckInCompleteAndReview(){
  var login=service.login(Map.of("email","user@chargefinder.example","password","Charge@123"));
  assertNotNull(login.get("token"));
  var stations=service.stations();assertFalse(stations.isEmpty());
  var station=(Map<String,Object>)stations.getFirst();
  long stationId=((Number)station.get("id")).longValue();
  Instant starts=Instant.now().plusSeconds(600);
  var slots=(List<Map<String,Object>>)(List<?>)service.slots(stationId,starts,60);
  var charger=slots.stream().filter(s->Boolean.TRUE.equals(s.get("available"))&&"CCS2".equals(s.get("connector"))).findFirst().orElseThrow();
  long vehicle=service.vehicles("user@chargefinder.example").getFirst().id;
  var form=Map.<String,Object>of("chargerId",charger.get("id"),"vehicleId",vehicle,"startsAt",starts.toString(),"minutes",60,"energyKwh",10);
  var booked=service.reserve("user@chargefinder.example",form);long id=((Number)booked.get("id")).longValue();
  assertEquals("RESERVED",booked.get("status"));
  assertThrows(ResponseStatusException.class,()->service.reserve("user@chargefinder.example",form));
  var confirmed=service.pay("user@chargefinder.example",id);assertEquals("CONFIRMED",confirmed.get("status"));
  assertThrows(ResponseStatusException.class,()->service.pay("user@chargefinder.example",id));
  assertThrows(ResponseStatusException.class,()->service.progress("owner@chargefinder.example",id,Map.of("action","START","code","WRONG")));
  assertEquals("CHARGING",service.progress("owner@chargefinder.example",id,Map.of("action","START","code",booked.get("code"))).get("status"));
  assertEquals("COMPLETED",service.progress("owner@chargefinder.example",id,Map.of("action","COMPLETE")).get("status"));
  service.review("user@chargefinder.example",id,Map.of("rating",5,"comment","Easy demo booking"));
  assertEquals(1,((Number)service.stationDetails(stationId).get("reviewCount")).intValue());
 }
}
