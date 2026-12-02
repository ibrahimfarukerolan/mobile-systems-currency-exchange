\# Lab 05 – Web Service and Database Foundation



\## Project Information



\- Project: Mobile Currency Exchange System

\- Course: Networking Issues in Mobile Systems

\- Laboratory: Lab 05

\- Date: 02 December 2026



\## 1. Objective



The objective of this laboratory is to implement the web

service and database foundation based on the M1 design.



The implementation provides one complete read operation

and one complete write operation, including input

validation, password hashing and structured error responses.



\## 2. Technologies



| Technology | Purpose |

|---|---|

| Java 21 | Backend development |

| Spring Boot 4.2.0 | REST API |

| PostgreSQL 17.12 | Database |

| Spring Data JPA | Database operations |

| Hibernate | Object-relational mapping |

| Maven | Dependency management |

| BCrypt | Password hashing |

| Jakarta Validation | Input validation |

| pgAdmin 4 | Database verification |

| PowerShell and curl | API testing |



\## 3. System Architecture



```mermaid

flowchart TD

&#x20;   A\[API Test Client] --> B\[REST Controller]

&#x20;   B --> C\[Service Layer]

&#x20;   C --> D\[JPA Repository]

&#x20;   D --> E\[(PostgreSQL)]

&#x20;   C --> F\[BCrypt Password Encoder]

&#x20;   B --> G\[Global Exception Handler]

```



The backend follows a layered architecture.



\- Controller: Handles HTTP requests.

\- Service: Implements business logic.

\- Repository: Performs database operations.

\- Entity: Represents database tables.

\- DTO: Transfers and validates request and response data.

\- Exception Handler: Returns structured error messages.

\- Configuration: Configures the password encoder.



\## 4. Database Foundation



Database name: `currency\_exchange`



The database schema is initialized automatically using

`schema.sql`.



Test data is inserted using `data.sql`.



\### Implemented Tables



| Table | Purpose |

|---|---|

| users | Stores registered users |

| wallets | Provides the foundation for user wallets |

| exchange\_rates | Stores currency exchange rates |



```mermaid

erDiagram

&#x20;   USERS ||--o| WALLETS : owns



&#x20;   USERS {

&#x20;       UUID user\_id PK

&#x20;       VARCHAR email UK

&#x20;       VARCHAR password\_hash

&#x20;       VARCHAR full\_name

&#x20;       TIMESTAMP created\_at

&#x20;   }



&#x20;   WALLETS {

&#x20;       UUID wallet\_id PK

&#x20;       UUID user\_id FK

&#x20;       TIMESTAMP created\_at

&#x20;   }



&#x20;   EXCHANGE\_RATES {

&#x20;       UUID rate\_id PK

&#x20;       VARCHAR base\_currency

&#x20;       VARCHAR target\_currency

&#x20;       DECIMAL rate

&#x20;       DATE effective\_date

&#x20;       TIMESTAMP fetched\_at

&#x20;   }

```



\### Simulated Exchange Rates



| Base Currency | Target Currency | Rate |

|---|---|---:|

| EUR | PLN | 4.25 |

| USD | PLN | 3.90 |

| GBP | PLN | 5.10 |

| CHF | PLN | 4.55 |

| TRY | PLN | 0.095 |



These values are simulated test data and do not represent

live market exchange rates.



\## 5. Startup Instructions



\### Prerequisites



\- Java 21

\- PostgreSQL 17

\- Git

\- Internet connection for Maven dependencies



\### Step 1: Clone the Repository



```bash

git clone https://github.com/ibrahimfarukerolan/mobile-systems-currency-exchange.git

cd mobile-systems-currency-exchange/backend

```



\### Step 2: Create the Database



Connect to PostgreSQL using pgAdmin or psql and execute:



```sql

CREATE DATABASE currency\_exchange;

```



The database must be available on localhost port 5432.



\### Step 3: Configure Environment Variables



Windows PowerShell:



```powershell

$env:DB\_USERNAME = "postgres"

$env:DB\_PASSWORD = "YOUR\_LOCAL\_DATABASE\_PASSWORD"

```



Replace the placeholder with your local PostgreSQL password.



\### Step 4: Start the Backend



```powershell

.\\mvnw.cmd spring-boot:run

```



The application is available at:



http://localhost:8080



The database tables and simulated exchange rates are

initialized automatically.



\## 6. API Endpoints



| Method | Endpoint | Operation |

|---|---|---|

| GET | /api/rates | Retrieve stored exchange rates |

| POST | /api/auth/register | Register a new user |



\### 6.1 Read Operation



Endpoint:



GET /api/rates



Test:



```powershell

curl.exe -i http://localhost:8080/api/rates

```



Expected HTTP status: 200 OK.



The endpoint retrieves exchange rates directly from

the PostgreSQL database using Spring Data JPA.



\### 6.2 Write Operation



Endpoint:



POST /api/auth/register



Example request:



```json

{

&#x20;   "email": "student@example.com",

&#x20;   "password": "TestPassword123",

&#x20;   "fullName": "Test Student"

}

```



PowerShell test:



```powershell

$body = @{

&#x20;   email = "student@example.com"

&#x20;   password = "TestPassword123"

&#x20;   fullName = "Test Student"

} | ConvertTo-Json



$body | curl.exe -i -X POST "http://localhost:8080/api/auth/register" -H "Content-Type: application/json" --data-binary "@-"

```



Expected HTTP status: 201 Created.



Example response:



```json

{

&#x20;   "userId": "e1958ffd-f2b3-4aee-b534-1458f4a986b9",

&#x20;   "email": "student@example.com",

&#x20;   "fullName": "Test Student",

&#x20;   "message": "User registered successfully"

}

```



The UUID is generated automatically and will be different

for each newly registered user.



Use a new email address when repeating a successful

registration test on an existing database.



\## 7. Input Validation



The registration endpoint validates incoming data before

performing database operations.



| Field | Validation |

|---|---|

| Email | Required, valid format, maximum 255 characters |

| Password | Required, 8–72 characters, maximum 72 UTF-8 bytes |

| Full name | Required, maximum 150 characters |



Email addresses are normalized to lowercase.



Duplicate email addresses are rejected by the service.

The database also has a UNIQUE constraint on email.



\## 8. Error Handling



The GlobalExceptionHandler provides structured JSON

responses that a mobile client can interpret.



\### Invalid Input



HTTP status: 400 Bad Request



```json

{

&#x20;   "status": 400,

&#x20;   "message": "Validation failed",

&#x20;   "errors": {

&#x20;       "password": "Password must be between 8 and 72 characters",

&#x20;       "email": "Invalid email format",

&#x20;       "fullName": "Full name is required"

&#x20;   }

}

```



\### Duplicate Email



HTTP status: 409 Conflict



```json

{

&#x20;   "status": 409,

&#x20;   "message": "Email is already registered"

}

```



Malformed JSON requests are also handled with a

400 Bad Request response.



\## 9. Security Controls



\- Database credentials are supplied through environment variables.

\- Real database passwords are not stored in application.properties.

\- Passwords are hashed using BCrypt before database storage.

\- Password hashes are not included in registration responses.

\- Duplicate email addresses are prevented.

\- Input validation is performed at the API boundary.

\- Local secret files and build directories are excluded by .gitignore.



The current implementation is intended for local laboratory

testing and is not a production-ready authentication system.



\## 10. Test Results



| Test | Expected Result | Actual Result | Status |

|---|---|---|---|

| Database connection | Successful connection | Connected | PASS |

| Retrieve exchange rates | Stored exchange rates | 5 records | PASS |

| User registration | 201 Created | 201 | PASS |

| Invalid registration | 400 Bad Request | 400 | PASS |

| Duplicate email | 409 Conflict | 409 | PASS |

| Database persistence | User stored | 1 user found | PASS |

| Password storage | BCrypt hash format | $2a$10$, 60 characters | PASS |



\### Database Verification



```sql

SELECT

&#x20;   user\_id,

&#x20;   email,

&#x20;   full\_name,

&#x20;   LEFT(password\_hash, 7) AS hash\_prefix,

&#x20;   LENGTH(password\_hash) AS hash\_length,

&#x20;   created\_at

FROM users;

```



The database verification confirmed that the registered

user was stored successfully.



The password hash had a BCrypt prefix of `$2a$10$`

and a length of 60 characters.



Only one user record was present after the successful

registration and duplicate registration tests.



\## 11. Evidence



\### 11.1 Backend and Database Connection



!\[Backend connection](screenshots/01\_backend\_database\_connection.png)



\### 11.2 Simulated Database Records



!\[Database records](screenshots/02\_database\_seed\_data.png)



\### 11.3 Successful Read Operation



!\[GET exchange rates](screenshots/03\_get\_exchange\_rates.png)



\### 11.4 Successful Write Operation



!\[User registration](screenshots/04\_successful\_user\_registration.png)



\### 11.5 Input Validation



!\[Input validation](screenshots/05\_input\_validation.png)



\### 11.6 Duplicate Email Prevention



!\[Duplicate email](screenshots/06\_duplicate\_email\_test.png)



\### 11.7 Database and Password Hash Verification



!\[Database verification](screenshots/07\_database\_user\_verification.png)



\## 12. Design Changes Since M1



| M1 Design | Lab 05 Implementation | Reason |

|---|---|---|

| Six database tables | Three database tables | Incremental implementation |

| NBP API integration | Simulated exchange rates | Reproducible testing |

| User and wallet creation | User creation only | Wallet operations deferred |

| Complete authentication | Registration only | Focus on the write operation |

| Android mobile client | PowerShell and curl | Backend foundation testing |

| Planned exchange operations | Not implemented yet | Future laboratory work |



The exchange rates endpoint currently returns a JSON array

with numeric rate values.



The remaining database tables, wallet operations, login,

JWT authentication, NBP integration and mobile client

integration will be implemented in later stages.



\## 13. Git Revision



\- Branch: main

\- M1 baseline revision: 1df00f3

\- Lab 05 implementation revision: Pending commit



The final implementation revision will be recorded

after the Git commit is created.



\## 14. Conclusion



The web service and database foundation was implemented

and tested successfully.



The application retrieves stored exchange rates and

commits valid user registration data to PostgreSQL.



Invalid input and duplicate registrations are rejected

with structured HTTP error responses.



Database credentials are managed using environment

variables, and user passwords are stored as BCrypt hashes.



The implementation provides a foundation for future

mobile client integration and currency exchange operations.



