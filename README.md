# Smart Campus API

A RESTful API for managing rooms and sensors across a university campus, built using JAX-RS (Jersey) on Apache Tomcat 9. The API allows facilities managers to create and manage rooms, register sensors within those rooms, and log sensor readings over time.

## API Design Overview

The API is organised around three core resources:

- **Rooms** — physical spaces on campus with a capacity and a list of assigned sensors
- **Sensors** — devices deployed inside rooms that track metrics like temperature, CO2, and occupancy
- **Sensor Readings** — historical measurement records logged against a specific sensor

The base path for all endpoints is `/api/v1`. Resources follow a logical hierarchy:
- /api/v1
- /api/v1/rooms
- /api/v1/rooms/{roomId}
- /api/v1/sensors
- /api/v1/sensors/{sensorId}
- /api/v1/sensors/{sensorId}/readings


All data is stored in-memory using `ConcurrentHashMap`. No database is used. Data will reset when the server restarts.

Error responses follow a consistent JSON structure across all endpoints:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Room LIB-301 cannot be deleted as it still has active sensors.",
  "timestamp": 1718000000000
}
```

---

## Build and Launch Instructions

### Prerequisites

- Java 8 (JDK 1.8)
- Apache Maven 3.x
- Apache Tomcat 9.x

### Steps

**1. Clone the repository**

```bash
git clone https://github.com/manula2004/smart-campus-api.git
cd smart-campus-api
```

**2. Build the project**

```bash
mvn clean package
```

This will compile the project and generate a `.war` file inside the `target/` directory.

**3. Deploy to Tomcat**

Copy the generated WAR file into Tomcat's `webapps` folder:

```bash
cp target/coursework.war /path/to/tomcat9/webapps/
```

**4. Start Tomcat**

```bash
/path/to/tomcat9/bin/startup.sh
```

On Windows:

```bash
/path/to/tomcat9/bin/startup.bat
```

**5. Verify the server is running**

Open your browser and navigate to:
http://localhost:8080/coursework/api/v1

You should see the discovery response with version info and resource links.

---

## Sample curl Commands

**1. Get API discovery info**

```bash
curl -X GET http://localhost:8080/coursework/api/v1
```

**2. Create a room**

```bash
curl -X POST http://localhost:8080/coursework/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"LIB-301","name":"Library Quiet Study","capacity":50}'
```

**3. Register a sensor in a room**

```bash
curl -X POST http://localhost:8080/coursework/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-001","type":"Temperature","status":"ACTIVE","currentValue":0.0,"roomId":"LIB-301"}'
```

**4. Filter sensors by type**

```bash
curl -X GET "http://localhost:8080/coursework/api/v1/sensors?type=Temperature"
```

**5. Post a reading for a sensor**

```bash
curl -X POST http://localhost:8080/coursework/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"id":"READ-001","timestamp":1718000000000,"value":22.5}'
```

**6. Get all readings for a sensor**

```bash
curl -X GET http://localhost:8080/coursework/api/v1/sensors/TEMP-001/readings
```

**7. Delete a room**

```bash
curl -X DELETE http://localhost:8080/coursework/api/v1/rooms/ROOM-EMPTY
```



# Questions and answers

## Part 1: Setup & Discovery

**Q1: What is the default lifecycle of a JAX-RS Resource class? How does this impact in-memory data management?**

By default, JAX-RS creates a new instance of a resource class for every incoming HTTP request. This means any data stored as an instance-level field would be lost after each request. To avoid this, shared data must be stored in static objects outside the resource class. In this project, a `DataStore` class holds `static final` DAO instances so all requests access the same data. Since multiple requests can arrive at the same time on different threads, `ConcurrentHashMap` is used instead of a plain `HashMap` to prevent data corruption from concurrent access.

**Q2: Why is HATEOAS considered a hallmark of advanced RESTful design? How does it benefit client developers over static documentation?**

HATEOAS means that API responses include links to related resources, making the API self-describing. For example, a response for a room could include a direct link to its sensors. This benefits client developers because they do not need to manually construct URLs or constantly refer to external documentation — they can simply follow the links provided in the response. It also means that if a URL changes on the server side, clients automatically receive the updated link without any code changes on their end.

---

## Part 2: Room Management

**Q1: What are the implications of returning only IDs versus full room objects in a list response?**

Returning only IDs keeps the response small and reduces bandwidth usage, but forces the client to make additional requests to fetch the details of each room individually, which increases latency. Returning full room objects gives the client everything it needs in a single request, but produces a larger response payload. For this API, returning full objects is more practical since clients such as a facilities dashboard would typically need all room details at once rather than fetching them one by one.

**Q2: Is the DELETE operation idempotent in your implementation? Justify with what happens on repeated calls.**

The DELETE operation in this implementation is not fully idempotent. The first DELETE on an existing room returns `204 No Content`. If the same request is sent again, the room no longer exists so the server returns `404 Not Found`. While the server state is the same after both calls (the room is gone either way), the different response codes mean it does not meet the strict definition of idempotency. This is a deliberate design choice, as returning `404` gives the client more useful feedback than silently returning `204` for a resource that was never there.

---

## Part 3: Sensor Operations

**Q1: What happens if a client sends data in a format other than JSON when the endpoint uses `@Consumes(MediaType.APPLICATION_JSON)`?**

The `@Consumes(MediaType.APPLICATION_JSON)` annotation tells JAX-RS that the endpoint only accepts requests with a `Content-Type` of `application/json`. If a client sends a request with a different content type such as `text/plain` or `application/xml`, JAX-RS automatically rejects the request before it reaches the resource method and returns an HTTP `415 Unsupported Media Type` response. No custom handling is required for this — it is built into the JAX-RS content negotiation mechanism.

**Q2: Why is `@QueryParam` filtering superior to path-based filtering?**

Query parameters are the appropriate mechanism for filtering a collection because they are optional and composable. Multiple filters can be combined in a single request (e.g., `/sensors?type=CO2&status=ACTIVE`) without changing the URL structure. Path segments should identify a specific resource, not describe a filter condition. A path like `/sensors/type/CO2` is misleading because it implies `type/CO2` is a distinct resource. Using `@QueryParam` also means a single endpoint handles both filtered and unfiltered requests cleanly, whereas path-based filtering would require separate endpoint definitions.

---

## Part 4: Sub-Resources

**Q1: What are the architectural benefits of the Sub-Resource Locator pattern?**

The Sub-Resource Locator pattern improves separation of concerns by keeping related logic in dedicated classes. In this API, all reading-specific logic lives in `SensorReadingResource` rather than being added to `SensorResource`, keeping each class focused and easier to maintain. If new behaviour needs to be added to readings in the future, only `SensorReadingResource` needs to be changed. This approach prevents resource classes from becoming too large and complex, which is especially important in APIs with deeply nested resources.

---

## Part 5: Error Handling & Logging

**Q1: Why is HTTP 422 more semantically accurate than 404 when a referenced `roomId` is missing inside a valid JSON payload?**

A `404 Not Found` response means the URL being requested does not exist. In this case however, the URL `/api/v1/sensors` is valid — the problem is with the content of the request body, specifically that the `roomId` field references a room that does not exist. HTTP 422 Unprocessable Entity is designed for situations where the request is well-formed but cannot be processed due to a semantic or validation error within the payload. Using `422` is therefore more accurate because it tells the client that the request was received and understood, but failed due to invalid data inside it.

**Q2: What are the cybersecurity risks of exposing Java stack traces to external API consumers?**

Stack traces expose sensitive internal details such as class names, package structure, method names, and line numbers. This gives an attacker a detailed map of the application's internal structure, which can be used to identify weaknesses or target specific components. Stack traces can also reveal which libraries and versions are in use, allowing an attacker to look up known vulnerabilities for those versions. The `GlobalExceptionMapper` solves this by catching all unhandled exceptions, logging the full detail internally, and returning only a generic error message to the client.

**Q3: Why is it better to use JAX-RS filters for logging rather than inserting log statements into every resource method?**

Using filters centralises logging in one place, meaning it automatically applies to every request and response without modifying any resource class. If logging statements were added manually to every method, any change to the logging format would require updating every method individually, which is error-prone and repetitive. Filters keep resource classes focused purely on business logic and make the logging behaviour easier to maintain and extend in the future.
