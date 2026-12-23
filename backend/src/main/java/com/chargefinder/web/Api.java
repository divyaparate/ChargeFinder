package com.chargefinder.web;
import com.chargefinder.service.ChargeService;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.Instant;
import java.util.Map;
@RestController @RequestMapping("/api")
public class Api {
 final ChargeService s; public Api(ChargeService s){this.s=s;}
 @PostMapping("/auth/register") Object register(@RequestBody Map<String,Object>b){return s.register(b);}
 @PostMapping("/auth/login") Object login(@RequestBody Map<String,Object>b){return s.login(b);}
 @GetMapping("/me") Object me(Principal p){return s.me(p.getName());}
 @GetMapping("/public/stations") Object stations(){return s.stations();}
 @GetMapping("/public/stations/{id}") Object station(@PathVariable long id){return s.stationDetails(id);}
 @GetMapping("/public/stations/{id}/slots") Object slots(@PathVariable long id,@RequestParam String start,@RequestParam int minutes){return s.slots(id,Instant.parse(start),minutes);}
 @GetMapping("/notices") Object notices(Principal p){return s.notices(p.getName());}
 @PostMapping("/notices/read") void read(Principal p){s.readNotices(p.getName());}
 @GetMapping("/user/vehicles") Object vehicles(Principal p){return s.vehicles(p.getName());}
 @PostMapping("/user/vehicles") Object vehicle(Principal p,@RequestBody Map<String,Object>b){return s.vehicle(p.getName(),b);}
 @DeleteMapping("/user/vehicles/{id}") void deleteVehicle(Principal p,@PathVariable long id){s.removeVehicle(p.getName(),id);}
 @GetMapping("/user/bookings") Object bookings(Principal p){return s.bookings(p.getName());}
 @PostMapping("/user/bookings") Object reserve(Principal p,@RequestBody Map<String,Object>b){return s.reserve(p.getName(),b);}
 @PostMapping("/user/bookings/{id}/pay") Object pay(Principal p,@PathVariable long id){return s.pay(p.getName(),id);}
 @PostMapping("/user/bookings/{id}/cancel") Object cancel(Principal p,@PathVariable long id){return s.cancel(p.getName(),id);}
 @PostMapping("/user/bookings/{id}/review") void review(Principal p,@PathVariable long id,@RequestBody Map<String,Object>b){s.review(p.getName(),id,b);}
 @GetMapping("/user/tickets") Object tickets(Principal p){return s.tickets(p.getName());}
 @PostMapping("/user/tickets") Object ticket(Principal p,@RequestBody Map<String,Object>b){return s.ticket(p.getName(),b);}
 @GetMapping("/owner/stations") Object ownerStations(Principal p){return s.ownerStations(p.getName());}
 @PostMapping("/owner/stations") Object newStation(Principal p,@RequestBody Map<String,Object>b){return s.saveStation(p.getName(),null,b);}
 @PutMapping("/owner/stations/{id}") Object updateStation(Principal p,@PathVariable long id,@RequestBody Map<String,Object>b){return s.saveStation(p.getName(),id,b);}
 @PostMapping("/owner/stations/{id}/chargers") Object charger(Principal p,@PathVariable long id,@RequestBody Map<String,Object>b){return s.saveCharger(p.getName(),id,null,b);}
 @PutMapping("/owner/stations/{id}/chargers/{cid}") Object editCharger(Principal p,@PathVariable long id,@PathVariable long cid,@RequestBody Map<String,Object>b){return s.saveCharger(p.getName(),id,cid,b);}
 @GetMapping("/owner/bookings") Object ownerBookings(Principal p){return s.ownerBookings(p.getName());}
 @PostMapping("/owner/bookings/{id}/progress") Object progress(Principal p,@PathVariable long id,@RequestBody Map<String,Object>b){return s.progress(p.getName(),id,b);}
 @GetMapping("/admin/accounts") Object accounts(){return s.adminAccounts();}
 @PutMapping("/admin/accounts/{id}") void accountStatus(Principal p,@PathVariable long id,@RequestBody Map<String,Object>b){s.accountStatus(p.getName(),id,Boolean.TRUE.equals(b.get("active")));}
 @GetMapping("/admin/stations") Object adminStations(){return s.adminStations();}
 @PutMapping("/admin/stations/{id}") Object approve(@PathVariable long id,@RequestBody Map<String,Object>b){return s.approve(id,b);}
 @GetMapping("/admin/bookings") Object adminBookings(){return s.adminBookings();}
 @GetMapping("/admin/tickets") Object adminTickets(){return s.adminTickets();}
 @PutMapping("/admin/tickets/{id}") Object reply(@PathVariable long id,@RequestBody Map<String,Object>b){return s.reply(id,b);}
}
