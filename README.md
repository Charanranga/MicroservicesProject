# 🏥 Healthcare Vaccination & Citizen Microservices System

[![Java](https://img.shields.io/badge/Java-21-orange.svg?logo=openjdk)](https://www.oracle.com/java/)  
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen.svg?logo=springboot)](https://spring.io/projects/spring-boot)  
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.1.2-blue.svg)](https://spring.io/projects/spring-cloud)  
[![Resilience4j](https://img.shields.io/badge/Resilience4j-Circuit%20Breaker-red.svg)](https://resilience4j.readme.io/)  
[![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1.svg?logo=mysql&logoColor=white)](https://www.mysql.com/)

A resilient, scalable microservices-based architecture built with **Java 21**, **Spring Boot**, and **Spring Cloud**.

This system manages vaccination centers and citizen vaccine registrations with dynamic service discovery, API Gateway routing, load balancing, and fault tolerance via **Resilience4j Circuit Breaker**.

---

## 📑 Table of Contents

- [Architecture Overview](#-architecture-overview)
- [Microservices Ecosystem](#-microservices-ecosystem)
- [Key Features](#-key-features)
- [Tech Stack](#-tech-stack)
- [Prerequisites](#-prerequisites)
- [Database Setup](#-database-setup)
- [Installation & Startup Guide](#-installation--startup-guide)
- [API Endpoints & Documentation](#-api-endpoints--documentation)
- [Circuit Breaker & Fault Tolerance Testing](#-circuit-breaker--fault-tolerance-testing)
- [Troubleshooting](#-troubleshooting)
- [License](#-license)

---

# 🏛 Architecture Overview

```mermaid
flowchart TD
    Client(["🌐 Client / Postman / Browser"])

    subgraph Edge Layer
        Gateway["🚪 API Gateway<br/>(:9090)"]
    end

    subgraph Service Registry
        Eureka["🔍 Eureka Discovery Server<br/>(:8761)"]
    end

    subgraph Core Services
        VaccinationService["💉 Vaccination Service<br/>(:8002)<br/>Resilience4j Circuit Breaker"]
        CitizenService["👤 Citizen Service<br/>(:8001)"]
    end

    subgraph Database Layer
        DB_Citizen[("🗄️ MySQL: bootdb")]
        DB_Vaccination[("🗄️ MySQL: vaccinationdb")]
    end

    Client -->|HTTP Requests| Gateway

    Gateway -.->|Fetch Registry| Eureka
    VaccinationService -.->|Register & Discover| Eureka
    CitizenService -.->|Register| Eureka

    Gateway -->|Route: /citizen/**| CitizenService
    Gateway -->|Route: /vaccinationcenter/**| VaccinationService

    VaccinationService -->|LoadBalanced RestTemplate<br/>Fallback on Failure| CitizenService

    CitizenService -->|JPA / Hibernate| DB_Citizen
    VaccinationService -->|JPA / Hibernate| DB_Vaccination
```

---

# 🧩 Microservices Ecosystem

| Microservice | Port | Description | Database |
|---|:---:|---|---|
| **`eureka-cloud-server`** | `8761` | Central Service Discovery server using Netflix Eureka. Tracks health and addresses of microservices. | None |
| **`API-GATEWAY`** | `9090` | Unified API entry point using Spring Cloud Gateway MVC + LoadBalancer. | None |
| **`Citizen-Service`** | `8001` | Manages citizen records linked to vaccination center IDs. | MySQL (`bootdb`) |
| **`Vaccination-Service`** | `8002` | Manages vaccination centers and communicates with Citizen Service to aggregate center and citizen details. | MySQL (`vaccinationdb`) |

---

# ⚡ Key Features

- **Service Discovery & Registry**  
  Automatic registration and heartbeat monitoring with Spring Cloud Netflix Eureka.

- **Dynamic API Gateway Routing**  
  Spring Cloud Gateway Server MVC with client-side load balancing:
  - `lb://CITIZEN-SERVICE`
  - `lb://VACCINATION-SERVICE`

- **Distributed Resilience**  
  Resilience4j Circuit Breaker is implemented on inter-service calls using `@CircuitBreaker`.

  If the Citizen Service is unavailable, the Vaccination Service gracefully triggers a fallback response instead of crashing.

- **Microservices Data Aggregation**  
  Aggregates vaccination center information and enrolled citizens through `@LoadBalanced RestTemplate`.

- **Database Decoupling**  
  Follows the **Database per Service** microservice design pattern using individual MySQL databases.

- **Observability**  
  Spring Boot Actuator provides real-time health checks and gateway route inspection.

---

# 🛠 Tech Stack

| Technology | Purpose |
|---|---|
| **Java 21** | Programming language |
| **Spring Boot 4.1.0** | Application framework |
| **Spring Cloud 2025.1.2** | Microservices infrastructure |
| **Spring Cloud Netflix Eureka** | Service discovery |
| **Spring Cloud Gateway Server WebMVC** | API Gateway |
| **Spring Cloud LoadBalancer** | Client-side load balancing |
| **Resilience4j** | Circuit breaker and fault tolerance |
| **Spring AOP** | Resilience4j integration |
| **Spring Data JPA** | Data persistence |
| **Hibernate** | ORM |
| **MySQL** | Database |
| **Maven** | Build tool |
| **Spring Boot Actuator** | Monitoring and health checks |

---

# 📋 Prerequisites

Before running the application, make sure you have:

### 1. Java

**JDK 21 or later**

Check your installation:

```bash
java -version
```

### 2. Maven

**Maven 3.9+**

Alternatively, use the Maven Wrapper included with each service:

```bash
./mvnw
```

### 3. MySQL

MySQL Server must be running on:

```text
localhost:3306
```

---

# 🗄️ Database Setup

Create the two required MySQL databases before starting the services.

```sql
CREATE DATABASE IF NOT EXISTS bootdb;
CREATE DATABASE IF NOT EXISTS vaccinationdb;
```

### Default Database Credentials

The documented `application.properties` configuration uses:

| Property | Value |
|---|---|
| Username | `root` |
| Password | `root` |
| Host | `localhost` |
| Port | `3306` |

Tables such as:

- `citizen`
- `vaccination_center`

will be automatically created or updated on startup through:

```properties
spring.jpa.hibernate.ddl-auto=update
```

> ⚠️ For production environments, use secure credentials instead of default MySQL credentials.

---

# 🚀 Installation & Startup Guide

## 1. Clone the Repository

```bash
git clone https://github.com/<your-username>/<your-repo-name>.git
cd MicroservicesProject
```

---

## ⚠️ Start Services in the Following Order

The recommended startup sequence is:

```text
1. Eureka Cloud Server
        ↓
2. Citizen Service
        ↓
3. Vaccination Service
        ↓
4. API Gateway
```

---

# 1️⃣ Start Eureka Cloud Server

Navigate to the Eureka service:

```bash
cd eureka-cloud-server
```

Start the application:

```bash
./mvnw spring-boot:run
```

Eureka runs on:

```text
http://localhost:8761
```

Open the Eureka dashboard in your browser:

```text
http://localhost:8761
```

Wait until Eureka is fully started before launching the other services.

---

# 2️⃣ Start Citizen Service

Navigate to:

```bash
cd Citizen-Service
```

Start the service:

```bash
./mvnw spring-boot:run
```

The Citizen Service runs on:

```text
http://localhost:8001
```

It registers with Eureka as:

```text
CITIZEN-SERVICE
```

---

# 3️⃣ Start Vaccination Service

Navigate to:

```bash
cd Vaccination-Service
```

Start the service:

```bash
./mvnw spring-boot:run
```

The Vaccination Service runs on:

```text
http://localhost:8002
```

It registers with Eureka as:

```text
VACCINATION-SERVICE
```

---

# 4️⃣ Start API Gateway

Navigate to:

```bash
cd API-GATEWAY
```

Start the gateway:

```bash
./mvnw spring-boot:run
```

The API Gateway runs on:

```text
http://localhost:9090
```

The gateway acts as the central router for client requests.

---

# 📖 API Endpoints & Documentation

## 1. Via API Gateway — Recommended

All requests can be routed through the API Gateway on port `9090`.

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/citizen/test` | Test Citizen Service connectivity |
| `POST` | `/citizen/add` | Register a new citizen |
| `GET` | `/citizen/getCitizen/{vaccinationCenterId}` | Get citizens registered for a center |
| `POST` | `/vaccinationcenter/add` | Add a vaccination center |
| `GET` | `/vaccinationcenter/id/{id}` | Get vaccination center with citizen list |

### Complete Gateway URLs

```text
GET  http://localhost:9090/citizen/test

POST http://localhost:9090/citizen/add

GET  http://localhost:9090/citizen/getCitizen/{vaccinationCenterId}

POST http://localhost:9090/vaccinationcenter/add

GET  http://localhost:9090/vaccinationcenter/id/{id}
```

---

# 2. 👤 Citizen Service

Direct service port:

```text
8001
```

## Health Check

### Request

```http
GET /citizen/test
```

### Response

```text
Welcome to Citizen Services
```

---

## Register Citizen

### Request

```http
POST /citizen/add
```

### Header

```http
Content-Type: application/json
```

### Request Body

```json
{
  "name": "John Doe",
  "vaccinationCenterId": 1
}
```

### Response

```json
{
  "id": 1,
  "name": "John Doe",
  "vaccinationCenterId": 1
}
```

---

## Get Citizens by Vaccination Center ID

### Request

```http
GET /citizen/getCitizen/1
```

### Response

```json
[
  {
    "id": 1,
    "name": "John Doe",
    "vaccinationCenterId": 1
  }
]
```

---

# 3. 💉 Vaccination Service

Direct service port:

```text
8002
```

## Add Vaccination Center

### Request

```http
POST /vaccinationcenter/add
```

### Header

```http
Content-Type: application/json
```

### Request Body

```json
{
  "centerName": "Apollo Health Center",
  "centerAddress": "Main Street, Sector 5, City"
}
```

### Response

```json
{
  "id": 1,
  "centerName": "Apollo Health Center",
  "centerAddress": "Main Street, Sector 5, City"
}
```

---

## Get Vaccination Center and Registered Citizens

This endpoint demonstrates microservice communication and data aggregation.

### Request

```http
GET /vaccinationcenter/id/1
```

### Response

```json
{
  "center": {
    "id": 1,
    "centerName": "Apollo Health Center",
    "centerAddress": "Main Street, Sector 5, City"
  },
  "citizens": [
    {
      "id": 1,
      "name": "John Doe",
      "vaccinationCenterId": 1
    }
  ]
}
```

---

# 🛡️ Circuit Breaker & Fault Tolerance

The Vaccination Service uses **Resilience4j Circuit Breaker** for communication with the Citizen Service.

The Circuit Breaker is configured for the:

```text
citizenService
```

Example configuration:

```properties
resilience4j.circuitbreaker.instances.citizenService.sliding-window-size=10
resilience4j.circuitbreaker.instances.citizenService.failure-rate-threshold=50
resilience4j.circuitbreaker.instances.citizenService.wait-duration-in-open-state=5s
```

---

# 🧪 Circuit Breaker Testing

You can test the fault-tolerance mechanism by intentionally stopping the Citizen Service.

## Step 1 — Start All Services

Start:

```text
Eureka Server
Citizen Service
Vaccination Service
API Gateway
```

Add a vaccination center and a citizen associated with center `#1`.

---

## Step 2 — Test Normal Communication

Call:

```http
GET http://localhost:9090/vaccinationcenter/id/1
```

Expected response:

```json
{
  "center": {
    "id": 1,
    "centerName": "Apollo Health Center",
    "centerAddress": "Main Street, Sector 5, City"
  },
  "citizens": [
    {
      "id": 1,
      "name": "John Doe",
      "vaccinationCenterId": 1
    }
  ]
}
```

---

## Step 3 — Stop Citizen Service

Stop the:

```text
Citizen-Service
```

process to simulate a service outage.

---

## Step 4 — Call the Aggregation Endpoint Again

```http
GET http://localhost:9090/vaccinationcenter/id/1
```

The Circuit Breaker should activate the fallback mechanism.

---

## Step 5 — Expected Fallback Response

```json
{
  "center": {
    "id": 1,
    "centerName": "Apollo Health Center",
    "centerAddress": "Main Street, Sector 5, City"
  },
  "citizens": []
}
```

Instead of returning an HTTP `500` error, the fallback method:

```text
citizenServiceFallback
```

executes and provides graceful service degradation.

---

# 🔄 Inter-Service Communication

The system uses REST-based communication between microservices.

The Vaccination Service communicates with the Citizen Service using:

```text
@LoadBalanced RestTemplate
```

### Communication Flow

```text
Client
   │
   ▼
API Gateway
   │
   ▼
Vaccination Service
   │
   │ LoadBalanced REST Call
   ▼
Citizen Service
   │
   ▼
MySQL
```

The Vaccination Service aggregates the response from Citizen Service with vaccination center information.

---

# 🔍 Service Discovery

Netflix Eureka provides centralized service discovery.

### Eureka Server

```text
http://localhost:8761
```

Registered services:

```text
CITIZEN-SERVICE
VACCINATION-SERVICE
API-GATEWAY
```

The gateway can dynamically route requests using service names such as:

```text
lb://CITIZEN-SERVICE
```

and:

```text
lb://VACCINATION-SERVICE
```

This removes the need to hardcode service IP addresses.

---

# 🚪 API Gateway

The API Gateway runs on:

```text
http://localhost:9090
```

It provides:

- Centralized API access
- Dynamic routing
- Load balancing
- Service discovery integration
- Client-side routing
- Unified entry point for clients

### Routing Architecture

```text
                    Client
                      │
                      ▼
               API Gateway
                  :9090
                      │
          ┌───────────┴───────────┐
          │                       │
          ▼                       ▼
   Citizen Service        Vaccination Service
       :8001                    :8002
```

---

# 🗄️ Database Architecture

The project follows the **Database per Service** pattern.

```text
                 Microservices
                      │
          ┌───────────┴───────────┐
          │                       │
          ▼                       ▼
     Citizen Service       Vaccination Service
          │                       │
          ▼                       ▼
       bootdb              vaccinationdb
          │                       │
          ▼                       ▼
      citizen             vaccination_center
```

### Citizen Database

```text
Database: bootdb
Table: citizen
```

### Vaccination Database

```text
Database: vaccinationdb
Table: vaccination_center
```

Each microservice owns and manages its own data.

---

# 📊 Monitoring & Observability

The system uses **Spring Boot Actuator** for application monitoring.

Actuator can be used to inspect:

- Application health
- Service status
- Runtime information
- Gateway routes
- Microservice availability

This provides visibility into the health of the distributed system.

---

# 🧱 Project Architecture

```text
MicroservicesProject/
│
├── eureka-cloud-server/
│   └── Eureka Discovery Server
│
├── API-GATEWAY/
│   └── Spring Cloud Gateway
│
├── Citizen-Service/
│   ├── Controller
│   ├── Service
│   ├── Repository
│   ├── Entity
│   └── Configuration
│
└── Vaccination-Service/
    ├── Controller
    ├── Service
    ├── Repository
    ├── Entity
    ├── Resilience4j Configuration
    └── Configuration
```

---

# 🔧 Troubleshooting

| Issue | Cause | Solution |
|---|---|---|
| `UnknownHostException: CITIZEN-SERVICE` | Eureka registry hasn't synchronized or `@LoadBalanced` is missing | Allow approximately 30 seconds for Eureka discovery synchronization |
| `Access denied for user 'root'@'localhost'` | Incorrect MySQL credentials | Update `spring.datasource.username` and `spring.datasource.password` |
| `Table 'bootdb.citizen' doesn't exist` | Database was not created | Execute `CREATE DATABASE bootdb;` |
| Gateway returns `503 Service Unavailable` | Downstream services are not registered with Eureka | Open Eureka dashboard and verify registered service instances |

---

# 🔗 Service URLs

| Component | URL |
|---|---|
| Eureka Dashboard | `http://localhost:8761` |
| API Gateway | `http://localhost:9090` |
| Citizen Service | `http://localhost:8001` |
| Vaccination Service | `http://localhost:8002` |
| MySQL | `localhost:3306` |

---

# 🎯 Request Flow Example

A typical request to retrieve vaccination center information follows this flow:

```text
                        Client
                          │
                          ▼
                    API Gateway
                      :9090
                          │
                          ▼
                 Vaccination Service
                      :8002
                          │
                          ▼
               LoadBalanced RestTemplate
                          │
                          ▼
                   Citizen Service
                      :8001
                          │
                          ▼
                      MySQL
                     bootdb
```

The Vaccination Service combines:

```text
Vaccination Center Data
          +
Citizen Data
          ↓
Aggregated Response
```

If Citizen Service becomes unavailable:

```text
Vaccination Service
        │
        ▼
Citizen Service ❌
        │
        ▼
Resilience4j Circuit Breaker
        │
        ▼
Fallback Method
        │
        ▼
citizens: []
```

---

# 🌟 Why This Project?

This project demonstrates practical implementation of modern microservices concepts:

- Service discovery
- API Gateway
- Client-side load balancing
- Inter-service REST communication
- Database-per-service architecture
- Circuit breaker pattern
- Fault tolerance
- Graceful degradation
- Health monitoring
- Distributed application design

---

# 📜 License

This project is open-source and available under the **MIT License**.

See the [`LICENSE`](LICENSE) file for details.
