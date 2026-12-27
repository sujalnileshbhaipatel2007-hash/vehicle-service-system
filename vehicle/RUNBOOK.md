# Runbook (Windows PowerShell)

Needs JDK 21, Node.js 22.22 or newer, and MySQL 8 on port 3306. The first backend run needs internet access.
Start each window in the project's top folder (the one containing `vehicle` and `frontend`).

## 1. Database
Start MySQL. To create the database yourself, run this in MySQL Workbench:

    CREATE DATABASE IF NOT EXISTS services_db;

Back up an existing database first, because the backend updates its tables automatically.

## 2. Backend (http://localhost:8080)
    cd vehicle
    $env:DB_PASSWORD="your-mysql-password"
    $env:JWT_SECRET="any-long-random-text-of-32-or-more-characters"
    $env:ADMIN_EMAIL="you@example.com"
    $env:ADMIN_PASSWORD="at-least-8-characters"
    .\mvnw.cmd spring-boot:run

Wait for `Started VehicleApplication` and leave the window open. Stop with `Ctrl+C`.

- These settings last only while the window is open.
- While both `ADMIN_` values are set, that admin is created, or its password reset, at each start.
- Changing `JWT_SECRET` signs everyone out.

## 3. Frontend (http://localhost:5173)
In a second window:

    cd frontend
    npm install
    npm run dev

## 4. Test the app
1. Sign in as the admin.
2. Add a customer and a mechanic.
3. Create a service request and assign the mechanic.
4. Start work, then mark it completed.
5. On Invoices, generate and view the invoice.
6. Sign out and register a new user. Mechanic, status and invoice actions should be hidden.

Optional API test in Git Bash (needs `python3`), from the top folder while the backend is running:

    export ADMIN_EMAIL="you@example.com" ADMIN_PASSWORD="your-admin-password"
    ./scripts/smoke.sh

It adds test records, so use a development database.

## Troubleshooting
| Problem | Fix |
|---|---|
| `mvnw.cmd` is not recognized | Type `.\mvnw.cmd` |
| Port 8080 was already in use | Stop the other program, or use port 8081 (below) |
| Access denied for user 'root' | Check `DB_PASSWORD` |
| Communications link failure | Start MySQL |
| Could not resolve placeholder | Set `DB_PASSWORD` and `JWT_SECRET` in this window |
| Cannot reach the server | Check that the backend is running |

To use port 8081, set this in the backend window before starting:

    $env:SERVER_PORT="8081"

Then in the `frontend` folder, restart the frontend with:

    Set-Content .env "VITE_API_URL=http://localhost:8081"
    npm run dev