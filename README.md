# URL Shortener Service

This project is developed as part of a technical assignment to demonstrate clean architecture, in-memory data management, and containerization.

## 🌟 Key Features

* **Idempotent Shortening**: The same original URL will always return the same short code.
* **Redirection**: A dedicated API that redirects the shortened URL back to the original destination.
* **In-Memory Storage**: Uses thread-safe `ConcurrentHashMap` for  performance.
* **Top 3 Metrics**: An API to track which domains are shortened most frequently.
* **Clean Architecture**: Separation of concerns between Controllers, Services, and Repositories.
* **Dockerized**: Fully containerized using Java 17 (Eclipse Temurin).

---

## 🛠️ Tech Stack

* **Language**: Java 17 (utilizing modern features like Records and Streams)
* **Framework**: Spring Boot 3.x
* **Build Tool**: Maven
* **Containerization**: Docker
* **Testing**: JUnit 5 & Mockito

---

## 🏗️ Project Structure

```text
src/main/java/com/infracloud/url_shortener/
├── controller/    # REST API endpoints
├── service/       # Business logic (shortening & domain extraction)
├── repository/    # Thread-safe in-memory data storage
└── model/         # API Request/Response

```

---

## 🚀 Getting Started

### Prerequisites

* Java  installed
* Maven 3.6+ installed
* Docker Desktop (optional, for containerization)

### 1. Build and Run Locally (Maven)

```bash
# Clone the repository (Private)
git clone <your-repo-link>
cd url-shortener

# Build the project
mvn clean package

# Run the application
mvn spring-boot:run

```

The application will start on **`http://localhost:8080`**.

### 2. Run with Docker (Bonus)

Ensure you have built the `.jar` file using `mvn clean package` first.

```bash
# Build the Docker image
docker build -t url-shortener-app .

# Run the container
docker run -p 8080:8080 url-shortener-app

```

---

## 📡 API Reference

### 1. Shorten URL

**URL**: `/shorten`

**Method**: `POST`

**Payload**:

```json
{
  "url": "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
}

```

**Response**:

```json
{
  "shortUrl": "http://localhost:8080/abcd1234"
}

```

### 2. Redirection

**URL**: `/{shortCode}`

**Method**: `GET`

**Description**: Redirects to the original URL via HTTP 302. Returns 404 if the code is invalid.

### 3. Metrics API

**URL**: `/metrics`

**Method**: `GET`

**Description**: Returns the top 3 domain names shortened most frequently.
**Response**:

```json
[
  "youtube.com: 4",
  "udemy.com: 2",
  "wikipedia.org: 1"
]

```

---

## 🧪 Testing

The project includes Unit Tests to verify the idempotency logic and metrics calculation.

```bash
mvn test

```

---