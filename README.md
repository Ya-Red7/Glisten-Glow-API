# Glisten & Glow Pool Lighting Diagnostics API

A lightweight, centralized backend REST API built using Kotlin and the Ktor framework. This microservice is designed to streamline field operations for pool maintenance technicians, replacing fragmented manual logs with a single database that tracks underwater LED system health (voltage and color status) and core water chemistry metrics (pH levels).

---

## Technical Features & Validation Architecture

- **Clean Layered Design**: Follows a modular Controller-Repository pattern, ensuring data validation logic is structurally isolated from serialization routines.
- **Thread-Safe Memory Management**: Utilizes a `ConcurrentLinkedDeque` to safely handle multiple incoming technician payloads simultaneously without race conditions or memory faults.
- **Graceful Error Middleware**: Employs Ktor `StatusPages` to intercept parsing exceptions and domain validation errors globally, guaranteeing that malformed input triggers a clear JSON response instead of a raw server crash.

### Strict Physical Validation Rules
The API strictly enforces the laws of pool chemistry and physics on incoming payloads:
* **pH Level Boundary**: Must be an absolute value between `0.0` and `14.0` (inclusive).
* **Voltage Threshold**: Cannot drop below zero (`>= 0.0`).
* **Field Assertions**: Both `technicianID` and `poolLocation` are rejected if submitted as empty or blank strings.

---

## How to Start the Server Locally

### Prerequisites
- **Android Studio** (Koala or newer recommended) or **IntelliJ IDEA**.
- **Java Development Kit (JDK) 17** or higher.

### Launch Instructions
1. Clone this repository to your local directory.
2. Open the project folder within **Android Studio**.
3. Let Gradle download dependencies and sync completely (verify that the build output turns green).
4. Locate `src/main/kotlin/com/glistenglow/api/Application.kt` in the project hierarchy.
5. Click the green **Run** arrow next to the `fun main()` function.
6. Check the IDE run console. The server is active and listening when you see:  
   `[main] INFO  ktor.application - Responding at http://0.0.0.0:8080`

---

## API Endpoint Specification

### 1. Submit In-Field Service Log
Ingests raw diagnostic sensor data sent from a technician's mobile client.

* **URL Path**: `/service-logs`
* **HTTP Method**: `POST`
* **Headers**: `Content-Type: application/json`
* **Valid Request Payload**:
  ```json
  {
    "technicianID": "TECH-882",
    "poolLocation": "Malibu Coastal Estates - Main Pool",
    "voltageReading": 12.4,
    "lightColorStatus": "RGB(0, 255, 120)",
    "phLevel": 7.35
  }

```

* **Success Response (`21 Created`)**:
```json
{
  "id": "f5a7e3b1-8c9d-4e2a-af13-b54c86e2478a",
  "technicianID": "TECH-882",
  "poolLocation": "Malibu Coastal Estates - Main Pool",
  "voltageReading": 12.4,
  "lightColorStatus": "RGB(0, 255, 120)",
  "phLevel": 7.35,
  "timestamp": 1779145690321
}

```



### 2. View Diagnostic Summary Feed

Retrieves a list of the **most recent 10 logs** submitted across the entire fleet of field technicians.

* **URL Path**: `/summary`
* **HTTP Method**: `GET`
* **Headers**: `Accept: application/json`
* **Success Response (`200 OK`)**:
```json
[
  {
    "id": "f5a7e3b1-8c9d-4e2a-af13-b54c86e2478a",
    "technicianID": "TECH-882",
    "poolLocation": "Malibu Coastal Estates - Main Pool",
    "voltageReading": 12.4,
    "lightColorStatus": "RGB(0, 255, 120)",
    "phLevel": 7.35,
    "timestamp": 1779145690321
  }
]

```



---

## Verification & Testing Examples

### Live Verification via Terminal cURL

#### Submit a Valid Record:

```bash
curl -X POST http://localhost:8080/service-logs \
  -H "Content-Type: application/json" \
  -d '{"technicianID":"TECH-12","poolLocation":"North Resort Spa","voltageReading":13.1,"lightColorStatus":"Hex:#00FFFF","phLevel":7.2}'

```

#### Test Constraint Failures (Triggers `400 Bad Request` Error):

```bash
curl -X POST http://localhost:8080/service-logs \
  -H "Content-Type: application/json" \
  -d '{"technicianID":"TECH-12","poolLocation":"North Resort Spa","voltageReading":-4.5,"lightColorStatus":"Hex:#00FFFF","phLevel":6.8}'

```

*Expected Error Body:* `{"error": "Voltage reading cannot be negative."}`

---

## Diagnostic Error Handling Response Matrix

| Condition | Underlying System Exception | Transmitted HTTP Code | JSON Error Payload |
| --- | --- | --- | --- |
| Negative Voltage Entry | `IllegalArgumentException` | `400 Bad Request` | `{"error": "Voltage reading cannot be negative."}` |
| Extreme pH Measurement (>14) | `IllegalArgumentException` | `400 Bad Request` | `{"error": "pH level must be a valid measurement between 0.0 and 14.0."}` |
| Missing quotes/Missing commas | `SerializationException` | `400 Bad Request` | `{"error": "Malformed JSON request body: <Stack details>"}` |

```