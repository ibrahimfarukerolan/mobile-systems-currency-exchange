# Lab 06 | Mobile Client and Service Communication

## Objective

Connect a mobile client to the web service. Show a read action and an action that changes data. The user taps a button, sees progress, and gets the result from the service. Show validation errors and connection problems separately.

## Features and architecture

The Kotlin Android app has two screens. **Exchange Rates** loads stored, simulated rates and lets the user refresh. **Register** sends the form and shows the registered email after the service returns HTTP 201.

Jetpack Compose and Material 3 render the screens. The ViewModel uses coroutines and StateFlow to keep the current screen results during rotation. The repository translates Retrofit and OkHttp responses into app results. Moshi reads the JSON. Spring Boot validates registration and reads or writes data in PostgreSQL.

```mermaid
sequenceDiagram
    actor User
    participant App as Android app
    participant Service as Spring Boot
    participant DB as PostgreSQL
    alt Read exchange rates
        User->>App: Tap Refresh Rates
        App->>Service: GET /api/rates
        Service->>DB: Read stored rates
        DB-->>Service: Rate records
        Service-->>App: 200 and rates
        App-->>User: Show rates and dates
    else Register a valid new account
        User->>App: Tap Create Account
        App->>Service: POST /api/auth/register
        Service->>DB: Save user and password hash
        DB-->>Service: Commit
        Service-->>App: 201 and registered email
        App-->>User: Show confirmation
    end
```

| Endpoint | Request | Result |
| --- | --- | --- |
| `GET /api/rates` | No body | HTTP 200 with a list of rates, currency pairs and dates |
| `POST /api/auth/register` | JSON with `fullName`, `email` and `password` | HTTP 201 with `userId`, `email`, `fullName` and `message` |

### Screen states

- Rates start with a prompt to load. While a request runs, the screen shows a progress bar. It then displays the records, an empty message, or an error with a **Retry** button.
- Registration masks the password and disables the form during submission. A success message appears after HTTP 201 with a readable response.
- HTTP 400 shows the service validation message and marks any fields listed in its JSON. The app allows invalid input to reach the service so the lab can show this path.
- HTTP 409 marks the email field and explains that the email is already registered.
- A connection failure has its own message. A registration timeout or lost response can mean the service stored the user. Verify the account before trying again. The app does not automatically retry registration.
- HTTP 5xx has a separate server error message. For registration, check the account before resubmitting.

## Start the backend on Windows

Start your PostgreSQL 17 Windows service and make sure the `currency_exchange` database exists. Set `JAVA_HOME` to a Java 21 JDK. If your Android Studio includes Java 21 and uses its default Windows install location, run `$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'`.

In PowerShell, from the repository root:

```powershell
Set-Location backend
& (Join-Path $env:JAVA_HOME 'bin\java.exe') -version
$env:DB_USERNAME = 'postgres'
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'PostgreSQL password' -AsSecureString)).Password
.\mvnw.cmd '-Dspring-boot.run.arguments=--server.tomcat.basedir=target/lab06-tomcat --server.tomcat.accesslog.enabled=true' spring-boot:run
```

Use your own database username if it differs. The access log records requests and response codes without registration bodies. To stop the backend, press `Ctrl+C`. To restart it, run the Maven command again in the same PowerShell window. When finished, clear the session password with `Remove-Item Env:DB_PASSWORD`.

## Start the Android app

1. Open the `mobile` folder in Android Studio.
2. In **SDK Manager**, install **Android 15 (API 35)** and **Android SDK Build-Tools 35.0.0**. Set Gradle JDK to JDK 17 or the bundled Java 21 runtime.
3. Sync Gradle. The included wrapper uses Gradle 8.14. For a command-line build, run `.\gradlew.bat assembleDebug testDebugUnitTest` from `mobile`.
4. In **Device Manager**, create or start an Android Virtual Device. An API 35 image works for the lab. Run the `app` configuration with the **debug** build variant selected.
5. The emulator uses `http://10.0.2.2:8080/` to reach the development computer. Open **Exchange Rates** and tap **Refresh Rates**.

For a physical device, connect the phone and computer to the same Wi-Fi network. Find the computer's IPv4 address with `ipconfig`. In your user Gradle properties file, `%USERPROFILE%\.gradle\gradle.properties`, add `lab06ApiBaseUrl=http://YOUR_LAN_IP:8080/`, including the final slash. Sync and rerun the debug app. The computer must allow the phone to reach port 8080 on the private network. Remove that property to return to the emulator default. A one-time command-line override also works:

```powershell
.\gradlew.bat "-Plab06ApiBaseUrl=http://192.168.1.20:8080/" assembleDebug
```

The example IP is a placeholder for your computer's IP. Release builds require HTTPS and use the separately configured `lab06ReleaseApiBaseUrl`. The default release address is a placeholder.

## Manual test results

Tests were run on December 10, 2026 using the **Medium Phone API 36.1** emulator.

| Check | Result | Observation |
| --- | --- | --- |
| Spring Boot startup | PASS | The backend started successfully. |
| PostgreSQL connection | PASS | The backend connected to PostgreSQL 17.12. |
| Android Studio Gradle Sync | PASS | The project synced successfully. |
| Android debug build and launch | PASS | The debug app built and opened on the emulator. |
| `GET /api/rates` | PASS | HTTP 200. All five stored exchange rates appeared correctly. |
| Refresh Rates | PASS | The app loaded the rates again. |
| `POST /api/auth/register` | PASS | HTTP 201. The app showed the registration confirmation. |
| Invalid registration | PASS | HTTP 400. The app showed separate field messages for an invalid email and a short password. |
| Duplicate email | PASS | HTTP 409. The app showed the duplicate email message. |
| Backend unavailable | PASS | The app showed a connection error when the backend was unavailable. |
| Network recovery | PASS | **Retry** loaded the exchange rates after the backend was available again. |
| Backend HTTP access log | PASS | The log confirmed the HTTP requests and status codes below. |
| PostgreSQL user registration | PASS | The test user was stored in the database. |
| BCrypt password storage | PASS | The stored hash had prefix `$2a$10$` and length 60. |
| Duplicate registration prevention | PASS | Only one database row matched the test email after the duplicate request. |

### HTTP access log

| Time | Method | Endpoint | HTTP status |
| --- | --- | --- | --- |
| 14:44:10 | GET | `/api/rates` | 200 |
| 14:45:49 | POST | `/api/auth/register` | 201 |
| 14:47:31 | POST | `/api/auth/register` | 400 |
| 14:48:34 | POST | `/api/auth/register` | 409 |
| 14:50:25 | GET | `/api/rates` | 200 |

### Database evidence

| Field | Verified value |
| --- | --- |
| Email | `mobile.lab06@example.com` |
| Full name | Mobile Test Student |
| BCrypt prefix | `$2a$10$` |
| Hash length | 60 |
| Matching records | 1 |
| Registration date | 2026-12-10 |
| Registration time | 14:45:49 |

Run this query in pgAdmin to check the test record:

```sql
SELECT
    user_id,
    email,
    full_name,
    LEFT(password_hash, 7) AS hash_prefix,
    LENGTH(password_hash) AS hash_length,
    created_at
FROM users
WHERE email = 'mobile.lab06@example.com';
```

## Screenshot evidence

### 01. Exchange rates

![Exchange Rates screen showing five simulated rates](screenshots/01_mobile_exchange_rates.png)

### 03. Registration success

![Registration confirmation with the test email](screenshots/03_mobile_registration_success.png)

### 04. Validation errors

![Field validation messages for the invalid registration](screenshots/04_mobile_validation_error.png)

### 05. Duplicate email

![Registration screen showing that the email is already registered](screenshots/05_mobile_duplicate_email.png)

### 06. Backend unavailable

![Exchange Rates screen showing the connection error and Retry button](screenshots/06_mobile_network_unavailable.png)

### 07. Network recovery

![Exchange rates displayed again after tapping Retry](screenshots/07_mobile_network_recovery.png)

### 08. Backend access log

![Backend access log showing the requests and HTTP status codes](screenshots/08_backend_request_evidence.png)

### 09. Database verification

![pgAdmin showing one test user, the BCrypt prefix and the hash length](screenshots/09_database_user_verification.png)

## Loading state and remaining tests

The source code shows that `CurrencyViewModel` sets the rates state to `Loading` and the registration state to `Submitting` before the API calls. Both states show a progress bar in `MainActivity.kt`. The app disables **Refresh Rates** during loading and the registration form during submission.

The local backend responded too quickly to capture the progress bar during normal manual testing. The loading screenshot was not captured, and the loading state has no manual pass result.

The empty rates response, HTTP 5xx handling, and a registration timeout or lost response still need manual tests. There are no confirmed successful runs for the automated Android unit tests or backend regression tests.

## Design changes and limits

Lab 05 demonstrated these endpoints with PowerShell. Lab 06 adds the Android screens and HTTP communication. The M1 design also includes NBP data, login and wallet transactions. This lab uses the stored test rates and registration from Lab 05. Offline rate caching and a registration status lookup are outside these endpoints.

## Git revisions

- Target branch: `main`
- M1 baseline: `1df00f3`
- Lab 05 backend: `1a969cb`
- Lab 05 documentation: `f2a6c05`
- Lab 06: revision pending until the implementation is committed.

## Conclusion

The Android app loaded five rates and registered a test user through Spring Boot. The manual tests confirmed validation, duplicate email handling and recovery after a connection error. PostgreSQL stored one test user with a BCrypt password hash.
