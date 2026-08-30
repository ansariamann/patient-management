# Patient Management Microservices Platform

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen.svg)](https://github.com/example/patient-management)
[![Java](https://img.shields.io/badge/Java-21-blue.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A high-performance, event-driven microservices platform designed for managing healthcare patient records, authentication, billing, and real-time analytics. Built with **Java 21**, **Spring Boot**, **gRPC**, **Apache Kafka**, and **Spring Cloud Gateway**.

---

## Table of Contents

- [What the Project Does](#what-the-project-does)
- [Why the Project Is Useful](#why-the-project-is-useful)
- [Architecture & Microservices](#architecture--microservices)
- [How Users Can Get Started](#how-users-can-get-started)
  - [Prerequisites](#prerequisites)
  - [Building the Project](#building-the-project)
  - [Running the Services](#running-the-services)
  - [Usage Examples](#usage-examples)
- [Where Users Can Get Help](#where-users-can-get-help)
- [Who Maintains and Contributes](#who-maintains-and-contributes)

---

## What the Project Does

The **Patient Management Microservices Platform** provides a modern backend architecture for healthcare providers to process patient data securely and at scale. It offers centralized API routing, JWT authentication, gRPC inter-service communication for billing management, and event-driven analytics streams powered by Kafka.

---

## Why the Project Is Useful

- **Decoupled Architecture**: Each microservice runs independently, ensuring fault tolerance and isolated scalability.
- **High-Performance Communication**: Uses **gRPC** with Protocol Buffers for fast internal synchronous communication between services (e.g., Patient Service and Billing Service).
- **Event-Driven Streaming**: Leverages **Apache Kafka** to asynchronously broadcast patient events and billing updates to downstream consumers like the Analytics Service.
- **Secure Gateway & Authentication**: Centralized entry via **Spring Cloud Gateway** with JWT validation filters to enforce authentication across secure endpoints.
- **Cloud-Ready Infrastructure**: Includes AWS CDK infrastructure definitions and local deployment support via **LocalStack**.

---

## Architecture & Microservices

| Service | Port | Description |
| :--- | :--- | :--- |
| **API Gateway** | `4004` | Entry point handling routing, request filtering, and JWT verification. |
| **Auth Service** | `4005` | Handles user login, authentication, and JWT token issuance. |
| **Patient Service** | `4000` | Manages patient CRUD operations and triggers event/gRPC calls. |
| **Billing Service** | `4001` | Handles billing accounts via REST, gRPC (`BillingService`), and Kafka event streams. |
| **Analytics Service** | N/A | Consumes Kafka events for real-time reporting and analytics. |
| **Infrastructure** | N/A | AWS CDK infrastructure module with LocalStack support (`infrastructure/localstack-deploy.sh`). |

---

## How Users Can Get Started

### Prerequisites

Ensure you have the following installed on your machine:

- **Java Development Kit (JDK) 21** or later
- **Apache Maven 3.8+** (or use the included `./mvnw` wrapper per service)
- **Docker** and **Docker Compose** (for running databases, Kafka, and LocalStack)

---

### Building the Project

You can compile and package individual services or all microservices using Maven:

```bash
# Example: Build patient-service
cd patient-service
./mvnw clean package

# Example: Build api-gateway
cd ../api-gateway
./mvnw clean package
```

---

### Running the Services

1. **Start Infrastructure Dependencies** (Database, Kafka, LocalStack):
   If you have a local deployment script or AWS CDK setup:
   ```bash
   ./infrastructure/localstack-deploy.sh
   ```

2. **Start Microservices**:
   Run each service using Maven or Java executable JARs:

   ```bash
   # Start API Gateway (Port 4004)
   cd api-gateway && ./mvnw spring-boot:run

   # Start Auth Service (Port 4005)
   cd auth-service && ./mvnw spring-boot:run

   # Start Patient Service (Port 4000)
   cd patient-service && ./mvnw spring-boot:run

   # Start Billing Service (Port 4001)
   cd billing-service && ./mvnw spring-boot:run
   ```

---

### Usage Examples

Sample HTTP and gRPC requests are located under [`api-requests/`](api-requests/) and [`grpc-requests/`](grpc-requests/).

#### 1. Authenticate / Login
Request a JWT token via Auth Service:
```http
POST http://localhost:4004/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password"
}
```
*(Reference: [`api-requests/auth-service/login.http`](api-requests/auth-service/login.http))*

#### 2. Create Patient Record
Submit a new patient record through the API Gateway:
```http
POST http://localhost:4004/api/patients
Authorization: Bearer <YOUR_JWT_TOKEN>
Content-Type: application/json

{
  "name": "Jane Doe",
  "email": "jane.doe@example.com",
  "dateOfBirth": "1990-05-15",
  "address": "123 Main St"
}
```
*(Reference: [`api-requests/patient-service/create-patient.http`](api-requests/patient-service/create-patient.http))*

#### 3. Create Billing Account (gRPC)
*(Reference: [`grpc-requests/create-billing-account.http`](grpc-requests/create-billing-account.http))*

---

## Where Users Can Get Help

- **API Documentation (Swagger / OpenAPI)**:
  - Patient Service OpenAPI Specs: `http://localhost:4004/api-docs/patients`
  - Auth Service OpenAPI Specs: `http://localhost:4004/api-docs/auth`
- **Issue Tracking**: Submit issues and bug reports via GitHub Issues.
- **Request Samples**: Inspect pre-configured HTTP/gRPC request files in [`api-requests/`](api-requests/) and [`grpc-requests/`](grpc-requests/).

---

## Who Maintains and Contributes

### Maintainers
Maintained by the core Patient Management platform development team.

### Contributing
Contributions are welcome! To contribute:
1. Fork the repository.
2. Create a feature branch (`git checkout -b feature/amazing-feature`).
3. Commit your changes (`git commit -m 'Add amazing feature'`).
4. Push to the branch (`git push origin feature/amazing-feature`).
5. Open a Pull Request detailing your changes.
