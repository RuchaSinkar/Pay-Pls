# Pay Pls

**Payments for kids, without giving kids a wallet.**

In India, auto drivers and shopkeepers increasingly accept only UPI, but minors can't hold bank accounts or UPI IDs, so they end up carrying cash. PocketProxy lets a child scan a merchant's UPI QR code and send a payment *request* to a linked parent. The parent approves it and pays through their own UPI app (GPay, PhonePe, Paytm, etc.).

PocketProxy never holds or moves money. It is a request-and-approval layer that sits next to UPI, so it needs no wallet or PPI license.

---

## How it works

1. A parent and child each sign in with an email OTP.
2. The parent generates a 6-digit pairing code, and the child enters it to link accounts.
3. The child scans a merchant's UPI QR code. The app reads the payee UPI ID, name and optional amount.
4. The backend checks the parent's spend rules for that child:
   - Within the auto-approve limit and an allowed category: the request is **auto-approved**.
   - Otherwise it is marked **pending** and the parent gets a push notification.
5. The parent approves or denies. On approval, they pay in their own UPI app.
6. UPI apps don't reliably report payment success to third-party apps, so the parent taps **Mark as paid** to close the loop.
7. Pending requests that nobody answers expire automatically.

### Request lifecycle

```
PENDING ──► APPROVED ──► CONFIRMED
   │
   ├──► DENIED
   └──► EXPIRED   (auto, after the timeout)
```

---

## Tech stack

| Layer | Technology |
|---|---|
| Mobile app | React Native, Expo (Expo Router), `expo-camera`, `expo-secure-store` |
| Backend | Java, Spring Boot, Spring Security, Spring Data JPA |
| Database | PostgreSQL on Supabase (transaction pooler) |
| Auth | Passwordless email OTP (SMTP) and JWT |
| Push notifications | Firebase Cloud Messaging (Admin SDK) |
| Background jobs | Spring `@Scheduled` (request expiry) |

---

## Project structure

```
Pay-Pls/
├── paypls/                      # Spring Boot backend
│   └── src/main/java/com/example/paypls/
│       ├── config/              # JPA auditing, scheduling, Firebase, Security
│       ├── controller/          # REST controllers
│       ├── dto/                 # request / response DTOs
│       ├── entity/              # JPA entities
│       ├── enums/               # UserRole, RequestStatus, LinkStatus
│       ├── exception/           # custom exceptions + global handler
│       ├── repository/          # Spring Data repositories
│       ├── security/            # JWT filter, current-user provider
│       └── service/             # business logic
└── pocketproxy-mobile/          # Expo / React Native app
    └── src/app/                 # file-based routes (login, home, scan, confirm-payment)
```

---

## Backend setup

### Prerequisites
- JDK 17+
- Maven
- A Supabase project (or any PostgreSQL database)
- A Gmail account with an [App Password](https://myaccount.google.com/apppasswords) (2-Step Verification must be on)
- A Firebase project with a service-account key (for push notifications)

### Configuration

Create `src/main/resources/application.yml`. **Do not commit this file**, it contains secrets and is already in `.gitignore`.

```yaml
spring:
  datasource:
    url: jdbc:postgresql://<pooler-host>:6543/postgres?pgbouncer=true&prepareThreshold=0
    username: <supabase-pooler-username>
    password: <database-password>
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    open-in-view: false

  mail:
    host: smtp.gmail.com
    port: 587
    username: <your-gmail-address>
    password: <gmail-app-password>
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true

jwt:
  secret: "<long-random-string-at-least-32-chars>"
  expiration: 86400000   # 24 hours in ms

server:
  port: 8080
```

Place your Firebase service-account JSON in `src/main/resources/` and make sure it is git-ignored. Update the filename in `FirebaseConfig.java` to match.

### Run

```bash
cd paypls
./mvnw spring-boot:run
```

Hibernate creates the tables on first run (`ddl-auto: update`).

---

## Mobile app setup

### Prerequisites
- Node.js 18+
- Android Studio (SDK and platform-tools) with `ANDROID_HOME` set
- An Android phone with Developer Options and Wireless debugging enabled

### Install and run

```bash
cd pocketproxy-mobile
npm install
npx expo run:android          # first build, installs the dev client on your phone
npx expo start --dev-client   # day-to-day development
```

> **Why a dev build and not Expo Go?** The camera preview rendered black in Expo Go on some devices. A dev build compiles native modules for this app specifically.

### Connecting your phone to the local backend

Instead of hard-coding your laptop's changing LAN IP, tunnel the port over ADB:

```bash
adb pair <ip>:<pairing-port>        # once, via Wireless debugging > Pair device
adb connect <ip>:<port>             # whenever the connection drops
adb reverse tcp:8080 tcp:8080       # re-run after every reconnect
```

Then keep the API base URL as:

```js
const API_BASE = 'http://localhost:8080';
```

---

## API overview

All endpoints except `/api/auth/**` require `Authorization: Bearer <jwt>`.

### Auth
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/otp/request` | Send an OTP to an email. New users also send `name`, `phoneNumber`, `role` |
| POST | `/api/auth/otp/verify` | Verify the OTP and receive a JWT |

### Users
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create a user |
| GET | `/api/users/{id}` | Get a user |

### Account linking
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/linking/generate/{parentId}` | Parent generates a pairing code |
| POST | `/api/linking/consume` | Child submits the code to link accounts |

### Payment requests
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/requests` | Child creates a request (child ID comes from the token) |
| GET | `/api/requests/my-requests` | Requests created by the current child |
| GET | `/api/requests/my-approvals` | Requests awaiting the current parent |
| GET | `/api/requests/{id}` | Get one request |
| PATCH | `/api/requests/{id}/approve` | Parent approves |
| PATCH | `/api/requests/{id}/deny` | Parent denies |
| PATCH | `/api/requests/{id}/confirm` | Parent confirms the payment was made |

### Spend rules
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/spend-rules` | Create or update a child's rules |
| GET | `/api/spend-rules/{childId}` | Get a child's rules |

---

## Security model

- **Passwordless login:** OTPs are 6 digits, generated with `SecureRandom`, valid for 5 minutes and single-use.
- **Stateless JWT auth:** a Spring Security filter validates the token on every request.
- **Identity comes from the token, never the client:** a child can only create requests as themselves.
- **Ownership checks:** only the parent on a request can approve, deny or confirm it.
- **State-machine guards:** illegal transitions (for example, approving an expired request) return `409 Conflict`.

---

## Status

**Backend:** done and tested.
- OTP and JWT auth
- Parent-child linking
- Request lifecycle with auto-expiry
- Spend rules and auto-approval
- FCM wiring

**Mobile:** in progress.
- Login/OTP screen
- Home screen with approve/deny
- QR scan screen
- Confirm-payment screen

---

## License

Add your license here.
