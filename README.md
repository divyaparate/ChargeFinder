# ChargeFinder — EV Charging Station Finder

A complete educational Java full-stack project for EV drivers, station operators and administrators. Built with React, Vite, Spring Boot, Spring Security, JWT, JPA/Hibernate, H2 and MySQL. The responsive green/charcoal interface includes original generated photographic imagery, locator maps, accessible forms and role-specific dashboards.

## 1. Quick start on Windows (recommended)

### Install the prerequisites

- Java JDK 21. Verify with `java -version`.
- Node.js 22 LTS or newer. Verify with `node -v` and `npm -v`.
- Internet access for Maven and npm to download dependencies.
- Optional: MySQL Server and MySQL Workbench for the MySQL profile.

Extract the ZIP to a normal folder, e.g. `C:\Users\Divya\Downloads\ChargeFinder`.

### Terminal 1 — start the backend

Open Command Prompt or the VS Code terminal, change into the extracted project's backend directory.

```bat
cd backend
mvnw.cmd spring-boot:run
```

If Maven is installed, `mvn spring-boot:run` also works. In PowerShell use ` .\mvnw.cmd spring-boot:run` (without the leading space). Maven Wrapper downloads Maven on first run. Wait for Spring Boot's **Started ChargeFinderApplication** message. Leave this terminal running. Backend: http://localhost:8080.

By default, the backend uses a persistent H2 file database at `backend/data/chargefinder`. You do not have to install MySQL just to run the demonstration.

### Terminal 2 — start the React frontend

From the project root, open another terminal:

```bat
cd frontend
npm install
npm run dev
```

If PowerShell blocks npm.ps1, use `npm.cmd install` and `npm.cmd run dev`. Leave the frontend terminal running. Open **http://localhost:5173**.

Alternatively double-click `start-backend.bat` and then `start-frontend.bat` from the extracted root.

### Demo accounts

The database seeds these accounts only when seed mode is on and the account table is empty.

| Role | Email | Password |
|---|---|---|
| EV driver | user@chargefinder.example | Charge@123 |
| Station operator | owner@chargefinder.example | Charge@123 |
| Administrator | admin@chargefinder.example | Charge@123 |

On the login page, the three role shortcuts also fill the credentials. New users and owners may register. Admins cannot register from the public form.

## 2. Run with MySQL instead of H2

1. Start the local MySQL server.
2. Open MySQL Workbench; run `database/create_database.sql`.
3. Open Command Prompt inside `backend`. Update the example username/password to your local database credentials.

```bat
set SPRING_PROFILES_ACTIVE=mysql
set DB_USER=root
set DB_PASSWORD=YOUR_MYSQL_PASSWORD
set DB_URL=jdbc:mysql://localhost:3306/chargefinder_db?serverTimezone=UTC
mvnw.cmd spring-boot:run
```

PowerShell equivalent:

```powershell
$env:SPRING_PROFILES_ACTIVE="mysql"
$env:DB_USER="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
$env:DB_URL="jdbc:mysql://localhost:3306/chargefinder_db?serverTimezone=UTC"
.\mvnw.cmd spring-boot:run
```

Hibernate creates/updates the database tables automatically. The MySQL and H2 databases are separate. No real credentials are included. Run `USE chargefinder_db; SHOW TABLES;` in MySQL Workbench after startup. See [database model](docs/DATABASE.md).

## 3. Complete demo workflow

1. Open Home. Search Nashik, Mumbai or Pune. All six station names, photos and coordinates are illustrative; don't drive to a demo pin.
2. Sign in as EV driver. A compatible Tata Nexon EV vehicle is already added. Open **My vehicles** to add another EV.
3. Find stations, filter connector type, speed, reservability and reported availability. Sort by price, rating or straight-line distance after granting browser geolocation. Map tiles require internet.
4. Open **GreenHub City Centre** and choose a compatible CCS2 charging bay. Select a start time 10 minutes in the future, a 60-minute duration, and 20 kWh. Click **Check slot availability**, choose a bay and **Reserve slot**.
5. Open **My bookings** and click **Demo payment**. Confirm the local simulation. There is no actual transaction. Reservations expire after 15 minutes if unpaid, or at the slot start, whichever comes first.
6. Open **Show booking QR** and copy the booking verification code (the actual QR encodes the same text). The driver can print/download a demo text receipt.
7. Sign out. Sign in as **station owner**. Navigate to **Reservations**, choose **Check in**, and enter the customer's code. Check-in opens 15 minutes before the scheduled start and before its end. The owner can then complete the simulated charging session.
8. Sign back in as driver. View completed booking, receipt and submit a rating/review. The review appears in station details.
9. As the station operator, add a new station. Provide city, address, coordinates, facilities, reservation support, and add charging points. Change charger connector, capacity, rate and reported availability. New stations remain pending until approval.
10. Sign in as admin. Approve or reject the new station, manage accounts, view bookings and demo payment statuses, export CSV reports, and reply to support tickets.
11. Try cancellation before the start of a confirmed booking, and observe the simulated refund. Try two bookings for the same charger/time: the server rejects overlapping reservations. Notifications appear in the bell menu. Confirmed slot reminders are dispatched around 30 minutes before start by a periodic job.

## 4. Module list

### Driver
- Registration, login and role-specific session.
- EV profile and connector compatibility.
- Station search, filter, sorting, location permission, distance and interactive map.
- Charger availability inquiry, transactional overlapping-slot prevention, advance reservation and quote.
- Simulated payment, cancellation and demo refund state.
- QR code & operator verification, booking history, downloadable text receipt.
- Review after completed reservation, support requests, alerts and reminders.

### Station owner
- Add/edit station and reservation capability.
- Add/edit charging points, connector, power, reported status and per-kWh price.
- Customer reservations; manual check-in verification, session completion and cancellations.
- Bookings analytics and CSV export.

### Administrator
- Approve/reject/suspend stations.
- Enable/disable user and owner accounts.
- Platform bookings, payment status and reports.
- Reply to support tickets.

### Application design
- Original four-image photographic asset collection stored in `frontend/public`.
- Modern mobile-responsive layout, dark/light theme, map and EV-brand-inspired green visual system.
- Spring Security role checks and JWT authentication; BCrypt password hashes.
- Data persisted with JPA/Hibernate. Booking lock prevents concurrent overlaps on the same charging point.
- Optional SMTP notification support (off by default).

## 5. Project structure

```
ChargeFinder/
  backend/
    pom.xml
    mvnw / mvnw.cmd / .mvn/
    src/main/java/com/chargefinder/
      ChargeFinderApplication.java
      model/          JPA entities
      security/       JWT token creation and security filter
      service/        Business logic, reminders, demo data
      web/            REST controllers and errors
    src/main/resources/application.yml
    src/main/resources/application-mysql.yml
    src/test/java/    Booking and access-control tests
  frontend/
    package.json / package-lock.json
    vite.config.js
    public/          Local original images
    src/main.jsx     React screens and components
    src/style.css    Responsive design + theme
  database/create_database.sql
  docs/
  start-backend.bat
  start-frontend.bat
```

## 6. Test and build

Backend tests (from backend): `mvnw.cmd test`. They cover demo login, overlapping reservation rejection, payment, invalid verification code, check-in, completion, rating and protected-role routes. They use isolated in-memory H2 databases.

Frontend build (from frontend): `npm run build`. The dist folder contains production frontend assets. To use the built app outside Vite, configure hosting to serve index.html for SPA routes and reverse-proxy /api to the backend, or set VITE_API_URL before building and configure CORS_ORIGINS.

## 7. Configuration and troubleshooting

- Port 8080 in use: set SERVER_PORT=9090 in the backend environment and update frontend/vite.config.js proxy target to http://localhost:9090, then restart both servers.
- Frontend refuses connection: ensure backend is started and the Vite proxy's backend port matches.
- Port 5173 in use: Vite may select 5174. Set CORS_ORIGINS if directly calling the backend. The normal Vite proxy uses a relative /api URL.
- MySQL access denied: check DB_USER / DB_PASSWORD, running MySQL service and grant permissions.
- Map tiles may not display offline or if the provider is unreachable; station search still works.
- Optional SMTP: configure MAIL_ENABLED=true, MAIL_FROM plus standard Spring properties via environment variables SPRING_MAIL_HOST, SPRING_MAIL_PORT, SPRING_MAIL_USERNAME, SPRING_MAIL_PASSWORD, SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH=true and SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE=true as appropriate for your SMTP provider. In-app notices work without email.
- Default seed accounts and JWT secret are development-only. Never deploy the default secret or demo credentials publicly. Before any production use, choose a cryptographically random JWT_SECRET (at least 32 characters), turn SEED_DEMO=false, provision admin securely, add production-grade authorization auditing, migrations, rate limiting, session revocation, HTTPS, account verification and payment/telemetry integrations. JWTs expire after 8 hours. Tokens are stored locally for this demo.
- To reset the demo H2 database, first stop the app, back up and remove backend/data if you intentionally want to erase all demo bookings and users. Restart to reseed.

## 8. Important limitations

This is an educational prototype, not a live charging service. Availability is reported by station owners, not real-time hardware telemetry. Sample locations, names and generated photos are illustrative. The project does not integrate Razorpay, OCPP, actual charging-session control, camera QR scanning, real energy metering or real refunds. The payment simulation does not collect financial information, and the quote is energy estimate × per-kWh rate, not a final metered bill. The QR is verified by entering its encoded value. The demo receipt is a plain-text file, not a tax invoice. Optional SMTP is not enabled by default. All listed seed stations are illustrative 24-hour facilities. Use 24-hour stations in this prototype because operating-hour scheduling is not implemented.

Third-party map attribution is displayed on the Leaflet map. Google Maps directions are external links for illustrative pin coordinates, not a route recommendation. No GPS data is saved to the database by the search feature.

