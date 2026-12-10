# 📈 NSE Live Price – NIFTY 50 & BANK NIFTY

A Java Spring Boot application that fetches live Indian stock market index data directly from the NSE India API.

The application retrieves index information, processes the NSE API response, and provides structured JSON data through REST APIs.

## 🚀 Features

- Fetch live NSE index data.
- Get NIFTY 50 index information.
- Get BANK NIFTY index information.
- Fetch selected indices data.
- Support multiple index names and aliases.
- Integrate with NSE India API.
- Handle NSE API errors using custom exceptions.
- Convert API responses into Java DTO objects.
- REST API development using Spring Boot.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | REST API development |
| Spring Web | REST controllers |
| Spring Boot Data | Application framework |
| OkHttp | HTTP API communication |
| Jackson | JSON parsing |
| Maven | Dependency management |
| IntelliJ IDEA | Development environment |
| Postman | API testing |

## 🏗️ Project Architecture

The application follows a layered architecture.

- **Controller:** Handles incoming REST API requests.
- **Service:** Implements NSE data fetching and processing logic.
- **DTO:** Stores structured index information.
- **Exception:** Handles API and application errors.
- **Config:** Application configuration.

## 📂 Project Structure

```text
nseindialivedata/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/nseindialivedata/nseindialivedata/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       │   └── LiveDataController.java
│   │   │       ├── dto/
│   │   │       │   └── LiveDataDto.java
│   │   │       ├── entity/
│   │   │       ├── exception/
│   │   │       │   ├── GlobalExceptionHandler.java
│   │   │       │   └── LiveDataApiException.java
│   │   │       ├── repository/
│   │   │       ├── service/
│   │   │       │   ├── LiveDataService.java
│   │   │       │   └── LiveDataServiceImpl.java
│   │   │       └── NseindialivedataApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## 🔗 NSE API Integration

The application integrates with the NSE India API.

API URL:

`https://www.nseindia.com/api/allIndices`

The application uses OkHttp to communicate with NSE and Jackson ObjectMapper to parse the JSON response.

## 📊 Supported Indices

- NIFTY 50
- NIFTY BANK
- NIFTY FINANCIAL SERVICES
- NIFTY MIDCAP SELECT
- NIFTY NEXT 50

## 📋 Response Data

The application processes the following index information:

| Field | Description |
|---|---|
| indexSymbol | Index name |
| last | Latest index value |
| variation | Change in index value |
| percentChange | Percentage change |

## ⚙️ Prerequisites

- Java Development Kit (JDK)
- IntelliJ IDEA or another Java IDE
- Maven
- Postman (for API testing)
- Internet connection to access NSE India API

## ▶️ Running the Application

1. Clone or download the repository.
2. Open the project in IntelliJ IDEA.
3. Configure the required JDK.
4. Load Maven dependencies.
5. Run `NseindialivedataApplication.java`.
6. Test the REST APIs using Postman.

## ⚠️ Important Notes

- NSE API availability may vary.
- NSE may restrict automated requests.
- An active internet connection is required.
- Market data availability depends on NSE market data updates.

## 👨‍💻 Developer

**Ganesh Katti**

Java Backend Developer

GitHub: https://github.com/ganeshkatti

---

⭐ Thank you for visiting this project!
