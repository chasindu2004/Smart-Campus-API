# Smart Campus Sensor & Room Management API

### 5COSC022W Client-Server Architectures — Coursework 2025/26

A fully RESTful API built with **JAX-RS (Jersey 2.32)** and **Apache Tomcat**, implementing a campus-wide sensor and room management system. Built using in-memory data structures (HashMap/ArrayList) — no database used.

---

## Technology Stack

| Component             | Technology                               |
| --------------------- | ---------------------------------------- |
| Language              | Java 8                                   |
| JAX-RS Implementation | Jersey 2.32                              |
| JSON Serialization    | Jackson (jersey-media-json-jackson 2.32) |
| Server                | Apache Tomcat (via NetBeans)             |
| Build Tool            | Maven                                    |
| IDE                   | Apache NetBeans                          |

---

## Project Structure

```
Smart-Campus/
├── pom.xml
├── nb-configuration.xml
└── src/main/
    ├── java/com/smartcampus/
    │   ├── store/
    │   │   └── DataStore.java              # In-memory HashMap/ArrayList store
    │   ├── exception/
    │   │   ├── RoomNotFoundException.java
    │   │   ├── RoomNotFoundExceptionMapper.java
    │   │   ├── RoomNotEmptyException.java
    │   │   ├── RoomNotEmptyExceptionMapper.java
    │   │   ├── SensorNotFoundException.java
    │   │   ├── SensorNotFoundExceptionMapper.java
    │   │   ├── LinkedResourceNotFoundException.java
    │   │   ├── LinkedResourceNotFoundExceptionMapper.java
    │   │   ├── SensorUnavailableException.java
    │   │   ├── SensorUnavailableExceptionMapper.java
    │   │   └── GlobalExceptionMapper.java
    │   ├── filter/
    │   │   └── LoggingFilter.java
    │   ├── model/
    │   │   ├── Room.java
    │   │   ├── Sensor.java
    │   │   ├── SensorReading.java
    │   │   └── ErrorMessage.java
    │   └── resource/
    │       ├── DiscoveryResource.java
    │       ├── RoomResource.java
    │       ├── SensorResource.java
    │       └── SensorReadingResource.java
    └── webapp/
        ├── index.html
        ├── META-INF/context.xml
        └── WEB-INF/
            ├── web.xml
            └── beans.xml
```

---

## How to Build and Run

### Prerequisites

- Apache NetBeans (latest)
- Apache Tomcat 9.x configured in NetBeans
- JDK 8 or higher
- Maven (bundled with NetBeans)

### Steps

1. **Clone the project**
   `https://github.com/chasindu2004/Smart-Campus-API.git`

2. **Clean and Build**:
   Right-click the project → `Clean and Build`  
   Maven will download all Jersey/Jackson dependencies automatically.

3. **Run**:  
   Right-click the project → `Run`  
   Tomcat starts and deploys the WAR.

4. **Access the API**:  
   Open browser or Postman:  
   `http://localhost:8080/Smart-Campus/api/v1/`

---

## API Endpoints Summary

| Method | Path                                  | Description                            |
| ------ | ------------------------------------- | -------------------------------------- |
| GET    | `/api/v1/`                            | Discovery — API metadata and links     |
| GET    | `/api/v1/rooms`                       | List all rooms                         |
| POST   | `/api/v1/rooms`                       | Create a new room                      |
| GET    | `/api/v1/rooms/{roomId}`              | Get room by ID                         |
| DELETE | `/api/v1/rooms/{roomId}`              | Delete room (blocked if sensors exist) |
| GET    | `/api/v1/sensors`                     | List all sensors                       |
| GET    | `/api/v1/sensors?type={type}`         | Filter sensors by type                 |
| GET    | `/api/v1/sensors/{sensorId}`          | Get sensor by ID                       |
| POST   | `/api/v1/sensors`                     | Register a new sensor                  |
| DELETE | `/api/v1/sensors/{sensorId}`          | Delete a sensor                        |
| GET    | `/api/v1/sensors/{sensorId}/readings` | Get reading history                    |
| POST   | `/api/v1/sensors/{sensorId}/readings` | Add a new reading                      |

---

## Sample curl Commands

### 1. Discovery Endpoint

```bash
curl -X GET http://localhost:8080/Smart-Campus/api/v1/
```

### 2. Get All Rooms

```bash
curl -X GET http://localhost:8080/Smart-Campus/api/v1/rooms
```

### 3. Create a New Room

```bash
curl -X POST http://localhost:8080/Smart-Campus/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"CS-201","name":"CS Seminar Room","capacity":25}'
```

### 4. Create a New Sensor (linked to existing room)

```bash
curl -X POST http://localhost:8080/Smart-Campus/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-002","type":"CO2","status":"ACTIVE","currentValue":395.0,"roomId":"CS-201"}'
```

### 5. Filter Sensors by Type

```bash
curl -X GET "http://localhost:8080/Smart-Campus/api/v1/sensors?type=Temperature"
```

### 6. Post a Sensor Reading (updates parent sensor's currentValue)

```bash
curl -X POST http://localhost:8080/Smart-Campus/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":23.7}'
```

### 7. Get Sensor Readings History

```bash
curl -X GET http://localhost:8080/Smart-Campus/api/v1/sensors/TEMP-001/readings
```

### 8. Attempt to Delete a Room with Sensors (should return 409)

```bash
curl -X DELETE http://localhost:8080/Smart-Campus/api/v1/rooms/LIB-301
```

### 9. Attempt to Post Reading to MAINTENANCE Sensor (should return 403)

```bash
curl -X POST http://localhost:8080/Smart-Campus/api/v1/sensors/OCC-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":12.0}'
```

### 10. Attempt to Create Sensor with Invalid roomId (should return 422)

```bash
curl -X POST http://localhost:8080/Smart-Campus/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"FAKE-001","type":"CO2","status":"ACTIVE","currentValue":0.0,"roomId":"DOES-NOT-EXIST"}'
```

---

## Report — Answers to Coursework Questions

---

### Part 1 — Service Architecture & Setup

**Q: Explain the default lifecycle of a JAX-RS Resource class. Is a new instance created per request or is it a singleton? How does this affect in-memory data management?**

By default, JAX-RS uses a **per-request lifecycle**: a brand new instance of each resource class is instantiated for every incoming HTTP request and discarded once the response is sent. This means instance fields (non-static fields) are created fresh with each request and cannot hold state between calls.

This has a critical implication for in-memory data storage. If data were stored in instance fields of the resource class, every request would start with an empty dataset — all previously created rooms or sensors would be lost. To persist data across requests, all shared state must be stored in **static fields**, which belong to the class itself rather than any particular instance. In this project, the `DataStore` class holds all data in `static final` HashMap and ArrayList structures. Because static fields exist for the entire lifetime of the JVM process, they survive across all per-request resource instances.

In a multi-threaded web server like Tomcat, multiple requests may arrive simultaneously, meaning multiple resource instances access the same static collections concurrently. This creates a risk of race conditions (e.g., two requests simultaneously modifying the same HashMap). In production, this would be addressed with `ConcurrentHashMap` and `synchronized` blocks or `Collections.synchronizedList()`. For this coursework, the spec requires simple HashMap/ArrayList, so this is acknowledged as a known limitation of the in-memory approach.

---

**Q: Why is HATEOAS considered a hallmark of advanced RESTful design? How does it benefit client developers?**

HATEOAS (Hypermedia As The Engine Of Application State) is the principle that API responses should include hypermedia links that guide clients to related resources and valid next actions, rather than requiring clients to construct URLs from external documentation.

For example, a response to `GET /api/v1` in this project includes a `_links` map containing URLs for `/api/v1/rooms` and `/api/v1/sensors`. A client reading this response does not need to know those paths in advance — the API tells it.

Benefits for client developers:

1. **Reduced coupling**: clients do not hard-code server URLs. If the server restructures its paths, HATEOAS-driven clients adapt by following new links rather than breaking.
2. **Discoverability**: a new developer can explore the entire API starting from a single root URL, as each response reveals what actions are available next.
3. **Self-documentation**: the API itself communicates its structure at runtime, complementing static documentation.
4. **Workflow guidance**: responses can include only the links that are currently valid (e.g., a MAINTENANCE sensor response would not include a "post reading" link), preventing invalid operations before the client even attempts them.

---

### Part 2 — Room Management

**Q: When returning a list of rooms, what are the implications of returning only IDs versus full room objects?**

**Returning full objects:**

- Pros: Clients get everything in one request — no follow-up calls needed. Simpler client code.
- Cons: Higher bandwidth usage, especially for large collections. If clients only need names, transferring capacity and sensorIds arrays wastes bandwidth.

**Returning only IDs:**

- Pros: Lightweight initial response. Suitable when the client only needs to know what exists, then fetches details selectively.
- Cons: Forces N additional `GET /rooms/{id}` requests to retrieve details — the "N+1 problem". On a high-latency network this significantly degrades performance.

For this API, returning full objects is the better default because the Room model is compact and campus management dashboards typically need all fields. For very large deployments, pagination with partial representations (`?fields=id,name`) would be the production solution.

---

**Q: Is the DELETE operation idempotent in your implementation? Justify by describing what happens on repeated DELETE requests.**

Yes, DELETE is idempotent in terms of **server state effect**. Idempotency means that making the same request multiple times produces the same server state as making it once.

- **First DELETE call**: the room exists, is removed from the HashMap, server returns `204 No Content`.
- **Second DELETE call**: the room no longer exists, `RoomNotFoundException` is thrown, server returns `404 Not Found`.

After both calls, the server state is identical — the room is absent. The HTTP status code changes (204 → 404), but the REST spec defines idempotency in terms of state, not response codes. RFC 9110 confirms this: a 404 on a repeated DELETE is perfectly compliant. The key point is that no matter how many times the client sends `DELETE /rooms/LIB-301`, the room will never exist after the first successful call — there is no way for repeated calls to cause double-deletion or corrupt other data.

---

### Part 3 — Sensor Operations & Linking

**Q: Explain the technical consequences if a client sends data in a different format (e.g., text/plain) when @Consumes(APPLICATION_JSON) is declared.**

The `@Consumes(MediaType.APPLICATION_JSON)` annotation declares a contract: this method will only process requests whose `Content-Type` header is `application/json`. JAX-RS enforces this **before** the method body executes.

If a client sends `Content-Type: text/plain` or `Content-Type: application/xml`:

1. JAX-RS scans all registered resource methods for the requested path.
2. It finds that no method accepts the provided media type.
3. It automatically returns **HTTP 415 Unsupported Media Type** to the client.
4. The resource method is never invoked — no Java code from the method runs.

This is a framework-level content negotiation mechanism. It protects the API from receiving unparseable data and makes the contract explicit in code. Jackson, which handles the actual JSON deserialization, is not even involved — the rejection happens at the JAX-RS routing layer before deserialization is attempted.

---

**Q: Why is the query parameter approach (?type=CO2) generally superior to path-based filtering (/sensors/type/CO2)?**

REST conventions treat path segments as **resource identifiers** and query parameters as **modifiers or filters** on a resource collection. This distinction matters for several reasons:

1. **Semantic correctness**: `/sensors` identifies the sensor collection. `?type=CO2` refines a query against it. `/sensors/type/CO2` implies `type/CO2` is itself a resource, which is semantically misleading.

2. **Optionality**: `GET /sensors` is still a valid request returning all sensors. Adding `?type=CO2` optionally narrows it. With path-based filtering, `/sensors` and `/sensors/type/CO2` are two separate routes requiring separate method implementations.

3. **Composability**: Multiple filters compose naturally: `?type=CO2&status=ACTIVE`. Path-based composition (`/sensors/type/CO2/status/ACTIVE`) creates awkward, order-dependent URLs.

4. **Caching**: Query parameters are part of the URL cache key in HTTP caches and CDNs, behaving as expected. Path-based filters behave the same, but the URL is less readable and harder to document.

5. **REST maturity**: The standard for filtering, sorting, and searching collections (e.g., GitHub API, Stripe API) universally uses query parameters — it is the established industry convention.

---

### Part 4 — Sub-Resources

**Q: Discuss the architectural benefits of the Sub-Resource Locator pattern.**

The Sub-Resource Locator pattern allows a resource class to delegate handling of a sub-path to a separate class. In this API, `SensorResource` has a locator method annotated only with `@Path("/{sensorId}/readings")` (no HTTP method annotation) that returns a `SensorReadingResource` instance. JAX-RS then dispatches further requests on that path to the returned object.

Benefits:

1. **Separation of concerns**: `SensorResource` handles sensor CRUD. `SensorReadingResource` handles readings. Each class has one responsibility and can be understood, tested, and modified independently.

2. **Reduced class size**: Without the locator pattern, a single `SensorResource` class would contain methods for `/sensors`, `/sensors/{id}`, `/sensors/{id}/readings`, and `/sensors/{id}/readings/{rid}`. As an API grows to dozens of endpoints per resource, this becomes unmanageable. The locator keeps each class focused.

3. **Context injection**: The locator passes the `sensorId` into the sub-resource constructor. The sub-resource class always knows which sensor it is operating on, without needing path parameter annotations repeated everywhere.

4. **Reusability**: If another resource (e.g., a `BuildingResource`) needed to expose sensor readings, it could reuse `SensorReadingResource` by returning it from its own locator.

5. **Testability**: `SensorReadingResource` can be unit tested in isolation by simply constructing it with a sensor ID, without needing to mock the full JAX-RS request pipeline.

---

### Part 5 — Error Handling, Exception Mapping & Logging

**Q: Why is HTTP 422 more semantically accurate than 404 when the issue is a missing reference inside a valid JSON payload?**

HTTP 404 Not Found means the **requested URL** does not correspond to any resource on the server. When a client sends `POST /api/v1/sensors` with `roomId: "FAKE-ROOM"`, the URL `/api/v1/sensors` is perfectly valid and found. The problem is not that the endpoint is missing — it exists and processed the request. The problem is that the **content** of the request body references a resource that does not exist.

HTTP 422 Unprocessable Entity means: "The server understands the content type of the request body, and the syntax is correct, but it cannot process the contained instructions." This is precisely the situation: the JSON is syntactically valid, the `roomId` field is present and correctly formatted, but the referenced room does not exist in the system — a semantic validation failure.

Using 404 here would mislead clients into thinking the endpoint itself is missing, potentially causing them to check their URL rather than their request body. Using 422 communicates clearly: "Your request reached the right place, but the data inside it is invalid because it references something that does not exist."

---

**Q: From a cybersecurity standpoint, what risks are associated with exposing internal Java stack traces to API consumers?**

Exposing raw Java stack traces to external consumers is a significant security vulnerability known as **information leakage**. Specific risks include:

1. **Technology fingerprinting**: Stack traces reveal exact library names and versions (e.g., `jersey-server-2.32`, `jackson-databind-2.12.3`). Attackers cross-reference these against public CVE databases to find known vulnerabilities in those specific versions.

2. **Internal path disclosure**: Stack traces include absolute file paths on the server (e.g., `/opt/tomcat/webapps/Smart-Campus/...`). This reveals the server's directory structure, OS, and deployment conventions.

3. **Package and class structure exposure**: Fully qualified class names (e.g., `com.smartcampus.dao.DataStore`) reveal the internal code architecture. Attackers use this to make educated guesses about what other classes and methods exist, aiding targeted exploitation.

4. **Logic flow analysis**: The sequence of method calls in a stack trace reveals business logic flows and internal processing steps, helping attackers craft inputs designed to trigger specific code paths or exceptions.

5. **Denial of service facilitation**: If an attacker can reliably trigger a specific exception (e.g., a NullPointerException in a critical path), a stack trace confirms this — encouraging repeated exploitation.

The `GlobalExceptionMapper` in this project catches all `Throwable` instances, logs the full trace **server-side** (visible only to administrators), and returns only a generic, safe message to the client — eliminating all of the above risks.

---

**Q: Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging rather than manually inserting Logger.info() statements in every resource method?**

**Cross-cutting concerns** are behaviours that apply uniformly across the entire application regardless of business logic — logging, authentication, rate limiting, and CORS headers are classic examples.

Advantages of the filter approach over manual insertion:

1. **Consistency guaranteed**: A filter runs for every single request — it is impossible to forget to add it to a new endpoint. With manual insertion, any new method added without a Logger call silently breaks the logging contract.

2. **Single Responsibility Principle**: Resource methods should express business logic. Embedding logging inside them mixes concerns. `RoomResource.deleteRoom()` should be about deleting rooms, not about logging HTTP methods.

3. **Maintainability**: If the log format needs to change (e.g., adding a timestamp or correlation ID), editing one filter class propagates the change everywhere instantly. Manually updating every resource method across a large codebase is error-prone and labour-intensive.

4. **Non-invasive**: Filters can be added, removed, or replaced without touching any resource class. This makes it easy to swap logging frameworks or disable logging in test environments.

5. **Ordering and chaining**: Multiple filters can be chained in a defined order (e.g., authentication filter before logging filter), giving precise control over request processing pipelines.

---
