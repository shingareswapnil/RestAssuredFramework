# REST Assured API Automation Framework

A production-grade API test automation framework built with **Java**, **REST Assured**, **TestNG**, and **Extent Reports**.

---

## 🏗️ Project Structure

```
RestAssuredFramework/
├── pom.xml                                          ← Maven dependencies & build config
├── src/
│   ├── main/java/com/framework/
│   │   ├── base/
│   │   │   └── BaseTest.java                        ← Parent test class (lifecycle management)
│   │   ├── config/
│   │   │   └── ConfigManager.java                   ← Singleton config loader
│   │   └── utils/
│   │       ├── ExtentReportManager.java             ← Extent Reports (thread-safe)
│   │       ├── RequestBuilder.java                  ← REST Assured fluent HTTP client
│   │       ├── ResponseValidator.java               ← Chainable response assertions
│   │       └── TestDataGenerator.java               ← Dynamic test data via JavaFaker
│   └── test/
│       ├── java/com/framework/
│       │   ├── listeners/
│       │   │   ├── ExtentReportListener.java        ← TestNG → Extent bridge
│       │   │   └── RetryListener.java               ← Auto-retry on failure
│       │   └── tests/
│       │       ├── UserApiTest.java                 ← /users CRUD tests
│       │       ├── PostApiTest.java                 ← /unknown & pagination tests
│       │       └── AuthApiTest.java                 ← /login & /register tests
│       └── resources/
│           ├── config.properties                    ← Environment config
│           ├── log4j2.xml                           ← Logging configuration
│           └── testng.xml                           ← TestNG suite definition
└── reports/                                         ← Generated HTML reports (auto-created)
```

---

## 🚀 Getting Started

### Prerequisites

| Tool        | Version |
|-------------|---------|
| Java JDK    | 11+     |
| Maven       | 3.8+    |
| Eclipse IDE | 2023+   |

### Eclipse Setup

1. **Import Project**: `File → Import → Existing Maven Projects` → select this folder
2. **Install Lombok**: Download `lombok.jar`, run it, point to your Eclipse installation
3. **Wait for Maven** to download dependencies (check the progress bar)

---

## ▶️ Running Tests

### Run All Tests
```bash
mvn clean test
```

### Run Specific Suite
```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng.xml
```

### Run with Environment Override
```bash
mvn clean test -Denv=staging
```

### Run Specific Test Group
```bash
mvn clean test -Dgroups=smoke
```

### Run from Eclipse
- Right-click `testng.xml` → **Run As → TestNG Suite**
- Right-click any test class → **Run As → TestNG Test**

---

## 📊 Extent Report

After test execution, open the HTML report:
```
reports/ExtentReport_<timestamp>.html
```

The report includes:
- ✅ Pass / ❌ Fail / ⏭️ Skip status per test
- 📋 Step-by-step request/response logs
- 🏷️ Category tags (smoke / regression)
- 🖥️ System info (env, OS, Java version, user)
- 📈 Charts and dashboards

---

## ⚙️ Configuration

Edit `src/test/resources/config.properties`:

```properties
env=qa                              # Active environment
base.url.qa=https://reqres.in/api   # QA base URL
retry.count=2                       # Retry failed tests N times
```

Override at runtime:
```bash
mvn test -Denv=prod -Dbase.url.prod=https://your-api.com/api
```

---

## 🔌 Key Components

### RequestBuilder
```java
// GET with query params
Response response = RequestBuilder.get("/users", Map.of("page", 1));

// POST with body
Response response = RequestBuilder.post("/users", payload);

// Authenticated GET
Response response = RequestBuilder.getWithAuth("/profile", token);
```

### ResponseValidator (Fluent Assertions)
```java
ResponseValidator.assertThat(response)
    .statusCode(200)
    .contentTypeJson()
    .bodyContains("data.id", 2)
    .bodyNotNull("data.email")
    .responseTimeLessThan(3000);
```

### TestDataGenerator
```java
Map<String, Object> user = TestDataGenerator.generateUserPayload();
String email             = TestDataGenerator.randomEmail();
String name              = TestDataGenerator.randomFullName();
```

---

## 🏷️ TestNG Groups

| Group        | Purpose                   |
|--------------|---------------------------|
| `smoke`      | Critical path tests       |
| `regression` | Full regression suite     |

---

## 📦 Dependencies

| Library              | Purpose                         |
|----------------------|---------------------------------|
| REST Assured 5.4.0   | HTTP client & assertions        |
| TestNG 7.9.0         | Test framework & parallel exec  |
| Extent Reports 5.1.1 | HTML reporting                  |
| Jackson 2.16.1       | JSON serialization              |
| Lombok 1.18.30       | Reduce boilerplate              |
| Log4j2 2.22.1        | Logging                         |
| JavaFaker 1.0.2      | Dynamic test data               |
| AssertJ 3.25.1       | Fluent assertions               |

---

## 🌐 Demo API

This framework uses [reqres.in](https://reqres.in) as the demo API — no setup required!

To point to your own API:
1. Update `base.url.qa` in `config.properties`
2. Update endpoint constants in the test classes
3. Update POJO/payload structures as needed
