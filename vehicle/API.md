# Vehicle Service API

Base URL `http://localhost:8080`. Send `Authorization: Bearer <token>` on everything except login and register.
Reads return JSON. Writes and errors return **plain text** (except where noted). Tokens last 1 hour.

## Roles
- **USER** (every self-registration): front desk. Reads everything, adds/edits customers, creates service requests, links a customer.
- **ADMIN**: everything, including mechanics, assignment, status, deletes and invoices. Created only through `ADMIN_EMAIL` / `ADMIN_PASSWORD` at startup.

Errors: `400` validation, `401` missing/expired token or bad login, `403` wrong role, `404` not found, `409` conflict.

## Auth
| Method and path | Body | Returns |
|---|---|---|
| POST `/auth/register` | `{username, email, password}` (8–72 chars) | text; `409` if the email exists |
| POST `/auth/login` | `{email, password}` | the JWT as text |
| GET `/auth/me` | | `{username, email, role}` |

## Customers
| Method and path | Role | Notes |
|---|---|---|
| GET `/customer`, `/customer/dto`, `/customer/{id}` | any | `{customerId, customerName, phoneNumber}` |
| POST `/customer`, PUT `/customer/{id}` | any | `{customerName, phoneNumber}`; phone is 7–15 digits, spaces, hyphens, optional `+` |
| DELETE `/customer/{id}` | ADMIN | `409` if a service request references it |

## Mechanics
| Method and path | Role | Notes |
|---|---|---|
| GET `/mechanic`, `/mechanic/{id}`, `/mechanic/dto` | any | |
| POST `/mechanic`, PUT `/mechanic/{id}` | ADMIN | `{mechanicName, specialization, experience}` (0–60) |
| DELETE `/mechanic/{id}` | ADMIN | `409` if assigned to any request |

## Service requests (`/service`)
Object: `{requestId, ownerName, vehicleNumber, vehicleModel, serviceType, estimatedCost, status, customer, mechanics[], invoice}`

| Method and path | Role | Notes |
|---|---|---|
| GET `/service`, `/service/{id}`, `/service/dto/{id}` | any | |
| GET `/service/owner?ownerName=`, `/status?status=`, `/number?vehicleNumber=`, `/cost?estimatedCost=`, `/status/cost?status=&estimatedCost=`, `/DSC` | any | under `/service` |
| POST `/service` | any | `ownerName`, `vehicleNumber`, `estimatedCost > 0` required. `requestId` optional; `customer: {customerId}` optional. Starts `PENDING`; `mechanics` and `invoice` are ignored |
| PUT `/service/{id}` | ADMIN | full object; status follows the rules below |
| PUT `/service/{id}/status` | ADMIN | `{status}` |
| PUT `/service/{id}/mechanics` | ADMIN | JSON array of mechanic ids; replaces the list |
| PUT `/service/{id}/customer/{customerId}` | any | |
| PUT `/service/{id}/invoice/{invoiceId}` | ADMIN | links an existing, unused invoice |
| POST `/service/{id}/invoice` | ADMIN | `{amount?, paymentStatus?}`, returns the invoice as JSON; job must be `COMPLETED` |
| DELETE `/service/{id}` | ADMIN | `409` if invoiced |

Status: `PENDING → ASSIGNED | IN_PROGRESS | CANCELLED`, `ASSIGNED → PENDING | IN_PROGRESS | CANCELLED`,
`IN_PROGRESS → COMPLETED | CANCELLED`. `COMPLETED` and `CANCELLED` are final.
Assigning mechanics moves `PENDING` to `ASSIGNED`; clearing them moves it back.

## Invoices (`/invoice`)
| Method and path | Role | Notes |
|---|---|---|
| GET `/invoice`, `/invoice/{id}` | any | `{invoiceId, invoiceNumber, amount, paymentStatus}` |
| POST `/invoice` | ADMIN | `amount > 0`; number generated if blank; status `UNPAID` (default), `PENDING` or `PAID` |

## Changes from the original backend
- Login failure and duplicate email now return `401` / `409` (were `200` with the same text).
- Anonymous requests return `401`; role checks were added (previously any user could do anything).
- `customer` objects no longer include `serviceRequests` (it recursed endlessly once linked).
- POST can no longer overwrite an existing record by sending its id.
- Added: `/auth/me`, customer get/update/delete, mechanic delete, status and invoice-generation endpoints, DTOs `StatusUpdateDTO` and `InvoiceGenerateDTO`.
- `/customer/dto` now fills `customerId`.
- **Database schema: unchanged.** No columns or tables were added or altered; the new constraints are validation only.

## Cleanup notes
- The package `execption` and class `ServiceNotFoundExecption` are misspelled. Kept as they are. To fix, use your IDE's rename refactor (to `exception` / `ResourceNotFoundException`, since it now covers every entity) in one separate commit.
- `ErrorResponseDTO` is unused. Adopting it would change the error format for clients.
- Typo `getSerivceRequestByCost` is internal only.

## Known limits
- Anyone can self-register and then read all customer data. Close registration or add admin approval before exposing this publicly.
- Users are not linked to customers, so there is no "my vehicles only" view.
- Invoices cannot be marked paid after creation (no update endpoint).
- `requestId` is allocated as max + 1, safe for one backend instance only.
- The database password and JWT secret keep their old values as defaults and are in source. Rotate both and set `DB_PASSWORD` / `JWT_SECRET`.
