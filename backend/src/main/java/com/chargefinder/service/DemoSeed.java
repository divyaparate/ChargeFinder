package com.chargefinder.service;
import com.chargefinder.model.*;
import jakarta.persistence.EntityManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
@Component
public class DemoSeed implements CommandLineRunner{
 final EntityManager em;final PasswordEncoder encoder;@Value("${app.seed-demo}") boolean enabled;
 public DemoSeed(EntityManager em,PasswordEncoder encoder){this.em=em;this.encoder=encoder;}
 Account add(String name,String email,String role){Account a=new Account();a.name=name;a.email=email;a.role=role;a.passwordHash=encoder.encode("Charge@123");em.persist(a);return a;}
 @Override @Transactional public void run(String...args){
  if(!enabled||em.createQuery("select count(a) from Account a",Long.class).getSingleResult()>0)return;
  Account user=add("Divya","user@chargefinder.example","USER"),owner=add("ChargeFinder Network","owner@chargefinder.example","OWNER");add("Administrator","admin@chargefinder.example","ADMIN");
  Vehicle v=new Vehicle();v.userId=user.id;v.name="Tata Nexon EV";v.registration="MH 15 DEMO";v.connector="CCS2";em.persist(v);
  String[][] data={{"GreenHub City Centre","Nashik","College Road, Nashik","19.999","73.765","Coffee, Washroom, Wi-Fi","station-1"},{"VoltWay Highway Plaza","Nashik","Mumbai–Agra Highway, Nashik","19.962","73.813","Food court, Restroom, Parking","station-2"},{"UrbanCharge Koregaon","Pune","Koregaon Park, Pune","18.539","73.897","Coffee, Wi-Fi, Parking","station-3"},{"EcoDrive Central","Mumbai","Bandra Kurla Complex, Mumbai","19.069","72.867","Mall, Washroom, Parking","station-2"},{"AmpStop Indira Nagar","Nashik","Indira Nagar, Nashik","19.976","73.789","Parking, Washroom","station-3"},{"GreenGrid Hinjawadi","Pune","Hinjawadi Phase 1, Pune","18.591","73.738","Coffee, Parking","station-1"}};
  for(int i=0;i<data.length;i++){String[] d=data[i];Station s=new Station();s.ownerId=owner.id;s.name=d[0];s.city=d[1];s.address=d[2];s.latitude=Double.parseDouble(d[3]);s.longitude=Double.parseDouble(d[4]);s.amenities=d[5];s.image=d[6];s.description="Illustrative charging plaza with multiple connector options, 24-hour access and clear per-kWh pricing. Demonstration location only.";s.status="APPROVED";s.reservable=i!=5;em.persist(s);
   for(int j=0;j<3;j++){Charger c=new Charger();c.stationId=s.id;c.label="Bay "+(j+1);c.connector=j==2?"TYPE2":"CCS2";c.powerKw=j==2?22:(i%2==0?60:120);c.rate=BigDecimal.valueOf(15+i+j);c.status=j==1&&i%2==1?"MAINTENANCE":"AVAILABLE";em.persist(c);}
  }
 }
}
