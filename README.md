
# Vehicle Service Management

A full-stack app for a vehicle service workshop: customers, mechanics, service requests and invoices (in ₹).

## Tech stack
- **Backend:** Java 21, Spring Boot (Maven), Spring Security with JWT, Spring Data JPA, MySQL
- **Frontend:** React, TypeScript, Vite, React Router

## Features
- Register and login
- Dashboard based on the user's role
- Add, edit and delete customers and mechanics
- Create service requests, assign mechanics and update status
- Generate, view and print invoices

## Roles
| Action | Front desk (USER) | Admin |
|---|---|---|
| View records | Yes | Yes |
| Add and edit customers, create service requests | Yes | Yes |
| Manage mechanics, assign them, change status | No | Yes |
| Delete records, create invoices | No | Yes |

## Project structure
    vehicle/
    ├── vehicle/     Spring Boot backend
    ├── frontend/    React app
    ├── scripts/     smoke.sh (API test, needs bash)
    ├── API.md       Endpoint details
    └── RUNBOOK.md   Running and testing notes

## Requirements
- JDK 21
- Node.js 22.22 or newer
- MySQL 8 on port 3306

## Run on Windows (PowerShell)

### 1. Database
Start MySQL. The backend creates `services_db` if the MySQL user is allowed to. It connects as `root`. If your password differs from the one in `application.properties`, set it in the backend window:

    $env:DB_PASSWORD="your-mysql-password"

### 2. Backend
    cd vehicle\vehicle
    $env:ADMIN_EMAIL="you@example.com"
    $env:ADMIN_PASSWORD="choose-a-strong-password"
    .\mvnw.cmd spring-boot:run

Wait for `Started VehicleApplication`. The API runs at http://localhost:8080.

### 3. Frontend (second window)
    cd vehicle\frontend
    npm install
    npm run dev

Open http://localhost:5173 and sign in with the admin email and password.

## Service status flow
    PENDING → ASSIGNED → IN_PROGRESS → COMPLETED

A job can also be cancelled before it is completed, and can start without being assigned. Only completed jobs can be invoiced from the job.

## Troubleshooting
| Problem | Fix |
|---|---|
| `mvnw.cmd` is not recognized | Type `.\mvnw.cmd` |
| Port 8080 was already in use | Stop the other program, or set `$env:SERVER_PORT="8081"` and put `VITE_API_URL=http://localhost:8081` in `frontend\.env` |
| Cannot reach the server | Check that the backend is running |
| Access denied for user 'root' | Set `DB_PASSWORD` |

## Known limits
- Anyone can register and view customer data.
- An invoice's payment status cannot be changed after it is created.
- Change the default database password and JWT secret (`JWT_SECRET`) before sharing or deploying.
