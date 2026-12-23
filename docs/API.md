# REST API

Base URL: http://localhost:8080/api. JSON bodies and responses. Use Authorization: Bearer <token> for authenticated routes.

| Method | Path | Access |
|---|---|---|
| POST | /auth/register | Public (USER or OWNER) |
| POST | /auth/login | Public |
| GET | /public/stations | Public approved station list |
| GET | /public/stations/{id} | Public station details |
| GET | /public/stations/{id}/slots?start=ISO_INSTANT&minutes=60 | Public reported slot availability |
| GET | /me | Authenticated |
| GET | /notices | Authenticated |
| POST | /notices/read | Authenticated |
| GET / POST | /user/vehicles | Driver |
| DELETE | /user/vehicles/{id} | Driver (own, no booking history) |
| GET / POST | /user/bookings | Driver |
| POST | /user/bookings/{id}/pay | Driver demo pay |
| POST | /user/bookings/{id}/cancel | Driver |
| POST | /user/bookings/{id}/review | Driver |
| GET / POST | /user/tickets | Driver |
| GET / POST | /owner/stations | Owner |
| PUT | /owner/stations/{id} | Owner |
| POST | /owner/stations/{id}/chargers | Owner |
| PUT | /owner/stations/{id}/chargers/{cid} | Owner |
| GET | /owner/bookings | Owner |
| POST | /owner/bookings/{id}/progress | Owner |
| GET | /admin/accounts | Admin |
| PUT | /admin/accounts/{id} | Admin |
| GET | /admin/stations | Admin |
| PUT | /admin/stations/{id} | Admin |
| GET | /admin/bookings | Admin |
| GET | /admin/tickets | Admin |
| PUT | /admin/tickets/{id} | Admin |

## Sample bodies

Login: `{"email":"user@chargefinder.example","password":"Charge@123"}`

Register: `{"name":"EV Driver","email":"driver@example.com","password":"Example@123","role":"USER"}`

Vehicle: `{"name":"Tata Nexon EV","registration":"MH 15 AB 1234","connector":"CCS2"}`

Reserve: `{"vehicleId":1,"chargerId":1,"startsAt":"<future UTC ISO instant>","minutes":60,"energyKwh":20}`

Owner check-in: `{"action":"START","code":"<driver QR code>"}`

Owner complete: `{"action":"COMPLETE"}`

Admin station status: `{"status":"APPROVED"}`

Review: `{"rating":5,"comment":"Convenient booking"}`

Check station and vehicle IDs in current API responses; seeded IDs can vary. The JSON error response includes the message property. Spring Security returns HTTP 401 for unauthenticated requests and 403 for incorrect roles.

