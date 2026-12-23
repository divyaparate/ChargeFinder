package com.chargefinder.service;

import com.chargefinder.model.*;
import com.chargefinder.security.Jwt;
import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

@Service @Transactional
public class ChargeService {
 final EntityManager em; final PasswordEncoder encoder; final Jwt jwt; final ObjectProvider<JavaMailSender> mail;
 @Value("${app.mail-enabled:false}") boolean emailEnabled;
 @Value("${app.mail-from}") String mailFrom;
 public ChargeService(EntityManager em,PasswordEncoder encoder,Jwt jwt,ObjectProvider<JavaMailSender> mail){this.em=em;this.encoder=encoder;this.jwt=jwt;this.mail=mail;}
 static ResponseStatusException fail(HttpStatus s,String msg){return new ResponseStatusException(s,msg);}
 static void check(boolean ok,String msg){if(!ok)throw fail(HttpStatus.BAD_REQUEST,msg);}
 static void access(boolean ok){if(!ok)throw fail(HttpStatus.FORBIDDEN,"You do not have access to this record.");}
 static Map<String,Object> map(Object...args){Map<String,Object> r=new LinkedHashMap<>();for(int i=0;i<args.length;i+=2)r.put((String)args[i],args[i+1]);return r;}
 static String str(Map<String,Object> b,String key,int max){String s=Objects.toString(b.get(key),"").trim();check(!s.isBlank()&&s.length()<=max,key+" is required (max "+max+" characters).");return s;}
 static String opt(Map<String,Object> b,String k,int max){String s=Objects.toString(b.get(k),"").trim();check(s.length()<=max,k+" is too long.");return s;}
 static long id(Map<String,Object> b,String k){return Long.parseLong(str(b,k,30));}
 static int num(Map<String,Object> b,String k,int min,int max){int n=Integer.parseInt(str(b,k,12));check(n>=min&&n<=max,k+" must be between "+min+" and "+max);return n;}
 static BigDecimal decimal(Map<String,Object> b,String k,double min,double max){BigDecimal v=new BigDecimal(str(b,k,30));check(v.compareTo(BigDecimal.valueOf(min))>=0&&v.compareTo(BigDecimal.valueOf(max))<=0,k+" is out of range.");return v.setScale(2,RoundingMode.HALF_UP);}
 static String choice(Map<String,Object> b,String k,String...values){String s=str(b,k,40).toUpperCase(Locale.ROOT);check(List.of(values).contains(s),"Invalid "+k);return s;}
 <T> T get(Class<T> cls,Long id){T value=em.find(cls,id);if(value==null)throw fail(HttpStatus.NOT_FOUND,"Record not found.");return value;}
 <T> T lock(Class<T> cls,Long id){T value=em.find(cls,id,LockModeType.PESSIMISTIC_WRITE);if(value==null)throw fail(HttpStatus.NOT_FOUND,"Record not found.");return value;}
 <T> List<T> q(Class<T> cls,String where,Object...params){var t=em.createQuery("select x from "+cls.getSimpleName()+" x "+where,cls);for(int i=0;i<params.length;i+=2)t.setParameter((String)params[i],params[i+1]);return t.getResultList();}
 public Account account(String email){return q(Account.class,"where x.email=:e","e",email).stream().findFirst().orElseThrow(()->fail(HttpStatus.UNAUTHORIZED,"Account not found."));}
 Map<String,Object> user(Account a){return map("id",a.id,"name",a.name,"email",a.email,"role",a.role,"active",a.active);}
 public Map<String,Object> me(String email){return user(account(email));}
 public Map<String,Object> register(Map<String,Object>b){
  String email=str(b,"email",180).toLowerCase(Locale.ROOT),password=str(b,"password",72);
  check(email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"),"Enter a valid email.");check(password.length()>=8&&password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72,"Password must be 8–72 bytes.");
  check(q(Account.class,"where x.email=:e","e",email).isEmpty(),"Email already registered.");
  Account a=new Account();a.name=str(b,"name",100);a.email=email;a.passwordHash=encoder.encode(password);a.role=choice(b,"role","USER","OWNER");em.persist(a);return map("token",jwt.issue(email),"user",user(a));
 }
 public Map<String,Object> login(Map<String,Object>b){
  String email=str(b,"email",180).toLowerCase(Locale.ROOT);String pw=str(b,"password",72);
  Account a=q(Account.class,"where x.email=:e","e",email).stream().findFirst().orElse(null);
  if(a==null||!a.active||!encoder.matches(pw,a.passwordHash))throw fail(HttpStatus.UNAUTHORIZED,"Invalid email or password.");
  return map("token",jwt.issue(email),"user",user(a));
 }
 Map<String,Object> station(Station s){
  var chargers=q(Charger.class,"where x.stationId=:s order by x.id","s",s.id);
  var reviews=q(Review.class,"where x.stationId=:s order by x.createdAt desc","s",s.id);
  double rating=reviews.stream().mapToInt(r->r.rating).average().orElse(0);
  BigDecimal rate=chargers.stream().map(c->c.rate).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
  long available=chargers.stream().filter(c->c.status.equals("AVAILABLE")&&!overlap(c.id,Instant.now(),Instant.now().plusSeconds(1))&&q(Booking.class,"where x.chargerId=:c and x.status='CHARGING'","c",c.id).isEmpty()).count();
  return map("id",s.id,"name",s.name,"city",s.city,"address",s.address,"description",s.description,"latitude",s.latitude,"longitude",s.longitude,"amenities",s.amenities,"image",s.image,"status",s.status,"reservable",s.reservable,"updatedAt",s.updatedAt,"chargers",chargers,"available",available,"rate",rate,"rating",rating,"reviewCount",reviews.size(),"reviews",reviews.stream().map(r->map("id",r.id,"rating",r.rating,"comment",r.comment,"name",get(Account.class,r.userId).name,"createdAt",r.createdAt)).toList());
 }
 public List<?> stations(){return q(Station.class,"where x.status='APPROVED' order by x.id").stream().map(this::station).toList();}
 public Map<String,Object> stationDetails(long id){Station s=get(Station.class,id);if(!s.status.equals("APPROVED"))throw fail(HttpStatus.NOT_FOUND,"Station is not published.");return station(s);}
 boolean overlap(long charger,Instant start,Instant end){
  return !q(Booking.class,"where x.chargerId=:c and x.startsAt<:end and x.endsAt>:start and (x.status in ('CONFIRMED','CHARGING') or (x.status='RESERVED' and x.createdAt>:cut))","c",charger,"start",start,"end",end,"cut",Instant.now().minusSeconds(900)).isEmpty();
 }
 public List<?> slots(long sid,Instant start,int minutes){
  Station s=get(Station.class,sid);check(s.status.equals("APPROVED")&&s.reservable,"Reservations are not supported here.");
  check(minutes>=30&&minutes<=180,"Duration must be 30–180 minutes.");
  check(start.isAfter(Instant.now().minusSeconds(30))&&start.isBefore(Instant.now().plus(Duration.ofDays(30))),"Choose a future time within 30 days.");
  Instant end=start.plusSeconds(minutes*60L);
  return q(Charger.class,"where x.stationId=:s","s",sid).stream().map(c->map("id",c.id,"label",c.label,"connector",c.connector,"powerKw",c.powerKw,"rate",c.rate,"available",c.status.equals("AVAILABLE")&&!overlap(c.id,start,end))).toList();
 }
 public List<Vehicle> vehicles(String email){return q(Vehicle.class,"where x.userId=:u order by x.id","u",account(email).id);}
 public Vehicle vehicle(String email,Map<String,Object>b){Vehicle v=new Vehicle();v.userId=account(email).id;v.name=str(b,"name",80);v.registration=str(b,"registration",30).toUpperCase(Locale.ROOT);v.connector=choice(b,"connector","CCS2","TYPE2","CHADEMO","GB/T");em.persist(v);return v;}
 public void removeVehicle(String email,long id){Vehicle v=get(Vehicle.class,id);access(v.userId.equals(account(email).id));check(q(Booking.class,"where x.vehicleId=:v","v",id).isEmpty(),"Vehicles with booking history cannot be removed.");em.remove(v);}
 Map<String,Object> booking(Booking b){
  Station s=get(Station.class,b.stationId);Charger c=get(Charger.class,b.chargerId);Vehicle v=get(Vehicle.class,b.vehicleId);
  Payment p=q(Payment.class,"where x.bookingId=:b","b",b.id).stream().findFirst().orElse(null);
  boolean reviewed=!q(Review.class,"where x.bookingId=:b","b",b.id).isEmpty();
  return map("id",b.id,"reference","CF-"+b.id,"stationId",s.id,"stationName",s.name,"address",s.address,"chargerLabel",c.label,"connector",c.connector,"vehicleName",v.name,"customerName",get(Account.class,b.userId).name,"startsAt",b.startsAt,"endsAt",b.endsAt,"status",b.status,"energyKwh",b.energyKwh,"rate",b.rate,"amount",b.amount,"code",b.code,"createdAt",b.createdAt,"payment",p,"reviewed",reviewed);
 }
 public List<?> bookings(String email){return q(Booking.class,"where x.userId=:u order by x.createdAt desc","u",account(email).id).stream().map(this::booking).toList();}
 public Map<String,Object> reserve(String email,Map<String,Object>b){
  Account a=account(email);Vehicle v=get(Vehicle.class,id(b,"vehicleId"));access(v.userId.equals(a.id));
  Charger c=lock(Charger.class,id(b,"chargerId"));Station s=get(Station.class,c.stationId);
  check(s.status.equals("APPROVED")&&s.reservable&&c.status.equals("AVAILABLE"),"This charger is not reservable.");
  check(c.connector.equals(v.connector),"This charger is incompatible with your vehicle.");
  Instant start=Instant.parse(str(b,"startsAt",60));int minutes=num(b,"minutes",30,180);Instant end=start.plusSeconds(minutes*60L);
  check(start.isAfter(Instant.now())&&start.isBefore(Instant.now().plus(Duration.ofDays(30))),"Select a future time within 30 days.");
  check(!overlap(c.id,start,end),"This charger was just booked. Please choose another slot.");
  BigDecimal energy=decimal(b,"energyKwh",1,150);
  check(energy.doubleValue()<=c.powerKw*minutes/60.0,"Requested energy exceeds the charger's theoretical capacity for this slot.");
  Booking booking=new Booking();booking.userId=a.id;booking.stationId=s.id;booking.chargerId=c.id;booking.vehicleId=v.id;booking.startsAt=start;booking.endsAt=end;booking.energyKwh=energy;booking.rate=c.rate;booking.amount=energy.multiply(c.rate).setScale(2,RoundingMode.HALF_UP);booking.code="CF-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase(Locale.ROOT);em.persist(booking);
  notice(a.id,"Slot reserved at "+s.name+". Complete the demo payment in 15 minutes.");return booking(booking);
 }
 public Map<String,Object> pay(String email,long bid){
  Account a=account(email);Booking b=lock(Booking.class,bid);access(b.userId.equals(a.id));
  check(b.status.equals("RESERVED")&&b.createdAt.plusSeconds(900).isAfter(Instant.now())&&b.startsAt.isAfter(Instant.now()),"Reservation has expired or was already paid.");
  check(get(Station.class,b.stationId).status.equals("APPROVED")&&get(Charger.class,b.chargerId).status.equals("AVAILABLE"),"Station or charger is no longer available.");
  Payment p=new Payment();p.bookingId=b.id;p.userId=a.id;p.amount=b.amount;p.reference="DEMO-"+UUID.randomUUID().toString().substring(0,12);em.persist(p);b.status="CONFIRMED";notice(a.id,"Booking "+b.code+" confirmed. Show your QR code at the station.");send(a.email,"ChargeFinder booking confirmed","Booking "+b.code+" at "+get(Station.class,b.stationId).name+" starts "+b.startsAt+". This is a demo payment.");return booking(b);
 }
 public Map<String,Object> cancel(String email,long bid){
  Booking b=lock(Booking.class,bid);Account a=account(email);access(b.userId.equals(a.id));check(List.of("RESERVED","CONFIRMED").contains(b.status)&&b.startsAt.isAfter(Instant.now()),"This booking cannot be cancelled now.");cancelBooking(b,"CANCELLED");return booking(b);
 }
 private void cancelBooking(Booking b,String status){b.status=status;for(Payment p:q(Payment.class,"where x.bookingId=:b","b",b.id))p.status="DEMO_REFUNDED";notice(b.userId,"Booking "+b.code+" "+status.toLowerCase(Locale.ROOT)+". Any demo payment was reversed.");}
 public void review(String email,long bid,Map<String,Object>b){
  Booking bk=lock(Booking.class,bid);Account a=account(email);access(bk.userId.equals(a.id));check(bk.status.equals("COMPLETED"),"Review after completing a charge.");check(q(Review.class,"where x.bookingId=:b","b",bid).isEmpty(),"Already reviewed.");
  Review r=new Review();r.bookingId=bid;r.stationId=bk.stationId;r.userId=a.id;r.rating=num(b,"rating",1,5);r.comment=str(b,"comment",1000);em.persist(r);
 }
 public List<Notice> notices(String email){return q(Notice.class,"where x.userId=:u order by x.createdAt desc","u",account(email).id);}
 public void readNotices(String email){for(Notice n:notices(email))n.seen=true;}
 void notice(Long uid,String msg){Notice n=new Notice();n.userId=uid;n.message=msg;em.persist(n);}
 void send(String email,String subject,String body){if(emailEnabled){try{var sender=mail.getIfAvailable();if(sender!=null){var msg=new SimpleMailMessage();msg.setFrom(mailFrom);msg.setTo(email);msg.setSubject(subject);msg.setText(body);sender.send(msg);}}catch(Exception e){System.err.println("Optional email could not be sent: "+e.getClass().getSimpleName());}}}
 public List<Ticket> tickets(String email){return q(Ticket.class,"where x.userId=:u order by x.createdAt desc","u",account(email).id);}
 public Ticket ticket(String email,Map<String,Object>b){Ticket t=new Ticket();t.userId=account(email).id;t.subject=str(b,"subject",150);t.message=str(b,"message",2000);em.persist(t);return t;}
 public List<?> ownerStations(String email){return q(Station.class,"where x.ownerId=:u order by x.id","u",account(email).id).stream().map(this::station).toList();}
 Station owned(String email,long sid){Station s=get(Station.class,sid);access(s.ownerId.equals(account(email).id));return s;}
 public Map<String,Object> saveStation(String email,Long sid,Map<String,Object>b){
  Station s=sid==null?new Station():owned(email,sid);if(sid==null){s.ownerId=account(email).id;s.status="PENDING";}
  s.name=str(b,"name",100);s.city=str(b,"city",80);s.address=str(b,"address",180);s.description=opt(b,"description",1500);
  s.latitude=Double.parseDouble(str(b,"latitude",30));s.longitude=Double.parseDouble(str(b,"longitude",30));check(Double.isFinite(s.latitude)&&Double.isFinite(s.longitude)&&Math.abs(s.latitude)<=90&&Math.abs(s.longitude)<=180,"Invalid coordinates.");
  s.amenities=opt(b,"amenities",250);s.reservable=Boolean.TRUE.equals(b.get("reservable"));if(s.image==null)s.image="station-2";s.updatedAt=Instant.now();
  if(sid==null)em.persist(s);return station(s);
 }
 public Charger saveCharger(String email,long sid,Long cid,Map<String,Object>b){
  Station s=owned(email,sid);Charger c=cid==null?new Charger():lock(Charger.class,cid);if(cid!=null)access(c.stationId.equals(s.id));c.stationId=s.id;
  c.label=str(b,"label",80);c.connector=choice(b,"connector","CCS2","TYPE2","CHADEMO","GB/T");c.powerKw=num(b,"powerKw",3,350);c.rate=decimal(b,"rate",1,100);c.status=choice(b,"status","AVAILABLE","BUSY","MAINTENANCE","OFFLINE");c.updatedAt=Instant.now();s.updatedAt=Instant.now();if(cid==null)em.persist(c);return c;
 }
 Map<String,Object> operatorBooking(Booking b){Map<String,Object> view=booking(b);view.put("code","CF-"+b.id);return view;}
 public List<?> ownerBookings(String email){Long uid=account(email).id;return q(Booking.class,"where x.stationId in (select s.id from Station s where s.ownerId=:u) order by x.createdAt desc","u",uid).stream().map(this::operatorBooking).toList();}
 public Map<String,Object> progress(String email,long bid,Map<String,Object>b){
  Booking bk=lock(Booking.class,bid);owned(email,bk.stationId);String action=choice(b,"action","START","COMPLETE","CANCEL");
  if(action.equals("START")){Charger c=lock(Charger.class,bk.chargerId);check(c.status.equals("AVAILABLE")&&get(Station.class,bk.stationId).status.equals("APPROVED"),"Charger or station is unavailable.");check(q(Booking.class,"where x.chargerId=:c and x.status='CHARGING'","c",c.id).isEmpty(),"A charging session is already active on this bay.");check(bk.status.equals("CONFIRMED"),"Booking must be confirmed.");check(bk.code.equals(str(b,"code",50)),"Invalid verification code.");check(Instant.now().isAfter(bk.startsAt.minusSeconds(900))&&Instant.now().isBefore(bk.endsAt),"Check-in is allowed within 15 minutes before your slot until its end.");bk.status="CHARGING";notice(bk.userId,"Charging session started for "+bk.code+".");}
  else if(action.equals("COMPLETE")){check(bk.status.equals("CHARGING"),"Only an active charging session can be completed.");bk.status="COMPLETED";notice(bk.userId,"Charging completed. Your demo receipt is available.");}
  else {check(List.of("CONFIRMED","RESERVED").contains(bk.status),"This booking cannot be cancelled.");cancelBooking(bk,"CANCELLED");}
  return operatorBooking(bk);
 }
 public List<?> adminAccounts(){return q(Account.class,"order by x.id").stream().map(this::user).toList();}
 public void accountStatus(String email,long id,boolean active){Account a=lock(Account.class,id);check(!a.role.equals("ADMIN"),"Admin accounts cannot be disabled here.");a.active=active;}
 public List<?> adminStations(){return q(Station.class,"order by x.id").stream().map(this::station).toList();}
 public Map<String,Object> approve(long id,Map<String,Object>b){Station s=lock(Station.class,id);s.status=choice(b,"status","APPROVED","REJECTED","SUSPENDED","PENDING");s.updatedAt=Instant.now();notice(s.ownerId,"Station "+s.name+" is now "+s.status.toLowerCase(Locale.ROOT)+".");return station(s);}
 public List<?> adminBookings(){return q(Booking.class,"order by x.createdAt desc").stream().map(this::operatorBooking).toList();}
 public List<Ticket> adminTickets(){return q(Ticket.class,"order by x.createdAt desc");}
 public Ticket reply(long id,Map<String,Object>b){Ticket t=lock(Ticket.class,id);t.reply=str(b,"reply",2000);t.status="RESOLVED";notice(t.userId,"Support replied to: "+t.subject);return t;}
 @Scheduled(fixedDelay=60000) public void reminders(){
  Instant now=Instant.now();
  for(Booking candidate:q(Booking.class,"where x.status='RESERVED' and (x.createdAt<:cut or x.startsAt<=:now)","cut",now.minusSeconds(900),"now",now)){Booking b=lock(Booking.class,candidate.id);if(b.status.equals("RESERVED"))cancelBooking(b,"EXPIRED");}
  for(Booking b:q(Booking.class,"where x.status='CONFIRMED' and x.endsAt<=:now","now",now)){b.status="MISSED";notice(b.userId,"Your booked slot "+b.code+" has ended without check-in.");}
  for(Booking b:q(Booking.class,"where x.status='CONFIRMED' and x.reminded=false and x.startsAt>:now and x.startsAt<=:soon","now",now,"soon",now.plusSeconds(1800))){b.reminded=true;notice(b.userId,"Reminder: booking "+b.code+" begins within 30 minutes.");send(get(Account.class,b.userId).email,"Charging reminder","Your ChargeFinder slot starts at "+b.startsAt+".");}
 }
}
