# StockMaster – Inventory Management System

## Project Overview

StockMaster is a web-based Inventory Management System developed to help small businesses manage their products and monitor stock levels efficiently.

The application provides an easy-to-use interface for managing product information, tracking inventory, identifying low-stock items, and viewing inventory statistics through a dashboard.

## Features

- **Dashboard:** Displays total products, total stock quantity, low-stock items, and total inventory value.
- **Add Products:** Add new products with name, category, quantity, price, and low-stock threshold.
- **View Products:** Display all available products in a structured table.
- **Update Products:** Edit existing product information.
- **Delete Products:** Remove products from inventory.
- **Search Products:** Search products by name.
- **Category Filter:** Filter products based on their categories.
- **Low-Stock Alerts:** Identify products whose quantities reach or fall below their defined thresholds.
- **Category-wise Summary:** View total stock quantities grouped by category.
- **Input Validation:** Validate product information before saving.

## Technologies Used

**Frontend**
- HTML
- CSS
- JavaScript

**Backend**
- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- REST APIs

**Database**
- MySQL 8.0

**Build Tool**
- Maven

## Project Architecture

The application follows a layered architecture:

1. **Frontend:** HTML, CSS, and JavaScript provide the user interface.
2. **Controller Layer:** Handles incoming REST API requests.
3. **Service Layer:** Contains the business logic.
4. **Repository Layer:** Performs database operations using Spring Data JPA.
5. **Database:** MySQL stores product information.

## Project Structure

```text
StockMaster/
├── src/
│   ├── main/
│   │   ├── java/com/stockmaster/stockmaster/
│   │   │   ├── controller/
│   │   │   │   └── ProductController.java
│   │   │   ├── entity/
│   │   │   │   └── Product.java
│   │   │   ├── repository/
│   │   │   │   └── ProductRepository.java
│   │   │   ├── service/
│   │   │   │   └── ProductService.java
│   │   │   └── StockmasterApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── index.html
│   │       │   ├── style.css
│   │       │   └── script.js
│   │       └── application.properties
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Database Configuration

1. Install MySQL Server.
2. Create the database:

```sql
CREATE DATABASE stockmaster_db;
```

3. Configure the database connection in `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/stockmaster_db
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

Set your database password as an environment variable before running the application.

## How to Run the Project

**Prerequisites**
- Java JDK 21
- MySQL Server 8.0
- Git

**Steps**

1. Clone the repository:

```bash
git clone https://github.com/Pranathi4475/StockMaster-Inventory-Management.git
```

2. Open the project folder:

```bash
cd StockMaster-Inventory-Management
```

3. Set your MySQL password in PowerShell:

```powershell
$env:DB_PASSWORD="your_mysql_password"
```

4. Start the Spring Boot application:

```powershell
.\mvnw.cmd spring-boot:run
```

5. Open the application in your browser:

```text
http://localhost:8080/
```

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/products` | Add a product |
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |
| GET | `/api/products/low-stock` | Get low-stock products |

## Learning Outcomes

- Understanding Java and Spring Boot application development.
- Building RESTful APIs.
- Connecting Java applications with MySQL.
- Implementing CRUD operations using Spring Data JPA.
- Developing interactive web interfaces using HTML, CSS, and JavaScript.
- Understanding layered backend architecture.

## Author

**Pranathi**

B.Tech – Computer Science and Engineering (Data Science)

GitHub: [Pranathi4475](https://github.com/Pranathi4475)