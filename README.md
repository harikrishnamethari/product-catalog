# Product Catalog Backend Service

A RESTful backend service for managing product catalogs. This service allows sellers to upload CSV files containing product information, validate the data, store it in a database, and query products through various filters.

## 🚀 Features

- **CSV Upload & Validation**: Upload product catalogs via CSV with comprehensive validation
- **Data Storage**: Persistent storage using H2 (default) or PostgreSQL
- **RESTful APIs**: Clean REST APIs for listing and searching products
- **Pagination Support**: Efficient pagination for large datasets
- **Advanced Search**: Filter products by brand, color, and price range
- **Unit Tests**: Comprehensive test coverage for services and controllers
- **Docker Support**: Fully containerized with Docker and Docker Compose

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker & Docker Compose (optional, for containerized deployment)

## 🛠️ Tech Stack

- **Framework**: Spring Boot 3.2.0
- **Database**: H2 (in-memory) / PostgreSQL
- **ORM**: Spring Data JPA
- **CSV Parsing**: OpenCSV
- **Build Tool**: Maven
- **Testing**: JUnit 5, Mockito

## 📦 Project Structure

```
product-catalog/
├── src/
│   ├── main/
│   │   ├── java/com/streamoid/catalog/
│   │   │   ├── ProductCatalogApplication.java
│   │   │   ├── controller/
│   │   │   │   └── ProductController.java
│   │   │   ├── service/
│   │   │   │   ├── ProductService.java
│   │   │   │   └── ValidationException.java
│   │   │   ├── repository/
│   │   │   │   └── ProductRepository.java
│   │   │   ├── model/
│   │   │   │   └── Product.java
│   │   │   └── dto/
│   │   │       ├── UploadResponse.java
│   │   │       └── ValidationError.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/streamoid/catalog/
│           ├── service/
│           │   └── ProductServiceTest.java
│           └── controller/
│               └── ProductControllerTest.java
├── pom.xml
├── Dockerfile
├── docker-compose.yml
└── README.md
```

## 🚀 Getting Started

### Option 1: Run Locally with Maven

1. **Clone the repository**
   ```bash
   git clone https://github.com/harikrishnamethari/product-catalog
   cd product-catalog
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the API**
   - Base URL: `http://localhost:8000`
   - H2 Console: `http://localhost:8000/h2-console`
     - JDBC URL: `jdbc:h2:mem:productdb`
     - Username: `sa`
     - Password: (leave empty)

### Option 2: Run with Docker

1. **Build and run using Docker Compose**
   ```bash
   docker-compose up --build
   ```

2. **Access the API**
   - API: `http://localhost:8000`
   - PostgreSQL: `localhost:5432`

### Option 3: Run Docker without Compose

1. **Build the Docker image**
   ```bash
   docker build -t product-catalog .
   ```

2. **Run the container**
   ```bash
   docker run -p 8000:8000 product-catalog
   ```

## 📚 API Documentation

### 1. Upload Products (CSV)

Upload a CSV file containing product information.

**Endpoint**: `POST /upload`

**Request**:
```bash
curl -X POST -F "file=@products.csv" http://localhost:8000/upload
```

**CSV Format**:
```csv
sku,name,brand,color,size,mrp,price,quantity
TSHIRT-RED-001,Classic Cotton T-Shirt,StreamThreads,Red,M,799,499,20
JEANS-BLU-032,Slim Fit Jeans,DenimWorks,Blue,32,1999,1599,15
```

**Validation Rules**:
- `sku`, `name`, `brand`, `mrp`, `price` are required fields
- `price` must be ≤ `mrp`
- `quantity` must be ≥ 0
- `sku` must be unique

**Success Response** (200 OK):
```json
{
  "stored": 15,
  "failed": []
}
```

**Response with Errors** (200 OK):
```json
{
  "stored": 13,
  "failed": [
    {
      "row": 5,
      "sku": "INVALID-001",
      "reason": "Price cannot be greater than MRP"
    },
    {
      "row": 8,
      "sku": "INVALID-002",
      "reason": "Quantity must be non-negative"
    }
  ]
}
```

**Error Responses**:
- `400 Bad Request`: File is empty or not a CSV
- `500 Internal Server Error`: Error processing file

---

### 2. List All Products

Retrieve all products with pagination support.

**Endpoint**: `GET /products`

**Query Parameters**:
- `page` (optional, default: 0): Page number (0-indexed)
- `limit` (optional, default: 10): Number of items per page

**Request**:
```bash
curl http://localhost:8000/products?page=0&limit=10
```

**Response** (200 OK):
```json
{
  "content": [
    {
      "id": 1,
      "sku": "TSHIRT-RED-001",
      "name": "Classic Cotton T-Shirt",
      "brand": "StreamThreads",
      "color": "Red",
      "size": "M",
      "mrp": 799.0,
      "price": 499.0,
      "quantity": 20
    },
    {
      "id": 2,
      "sku": "JEANS-BLU-032",
      "name": "Slim Fit Jeans",
      "brand": "DenimWorks",
      "color": "Blue",
      "size": "32",
      "mrp": 1999.0,
      "price": 1599.0,
      "quantity": 15
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 20,
  "totalPages": 2,
  "last": false,
  "first": true
}
```

---

### 3. Search Products

Search and filter products by various criteria.

**Endpoint**: `GET /products/search`

**Query Parameters**:
- `brand` (optional): Filter by brand name
- `color` (optional): Filter by color
- `minPrice` (optional): Minimum price filter
- `maxPrice` (optional): Maximum price filter
- `page` (optional, default: 0): Page number
- `limit` (optional, default: 10): Items per page

**Examples**:

1. **Search by Brand**:
   ```bash
   curl http://localhost:8000/products/search?brand=StreamThreads
   ```

2. **Search by Color**:
   ```bash
   curl http://localhost:8000/products/search?color=Red
   ```

3. **Search by Price Range**:
   ```bash
   curl http://localhost:8000/products/search?minPrice=500&maxPrice=2000
   ```

4. **Combined Filters**:
   ```bash
   curl "http://localhost:8000/products/search?brand=BloomWear&maxPrice=2500"
   ```

**Response** (200 OK):
```json
{
  "content": [
    {
      "id": 6,
      "sku": "DRESS-PNK-S",
      "name": "Floral Summer Dress",
      "brand": "BloomWear",
      "color": "Pink",
      "size": "S",
      "mrp": 2499.0,
      "price": 2199.0,
      "quantity": 10
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "first": true
}
```

## 🧪 Running Tests

### Run all tests:
```bash
mvn test
```

### Run specific test class:
```bash
mvn test -Dtest=ProductServiceTest
```

### Run with coverage:
```bash
mvn test jacoco:report
```

## 🗄️ Database Configuration

### Using H2 (Default - In-Memory)

The application uses H2 by default. Configuration in `application.properties`:
```properties
spring.datasource.url=jdbc:h2:mem:productdb
spring.datasource.username=sa
spring.datasource.password=
```

### Using PostgreSQL

1. **Update `application.properties`**:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/productdb
   spring.datasource.username=postgres
   spring.datasource.password=postgres
   spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
   ```

2. **Or use Docker Compose** (PostgreSQL included):
   ```bash
   docker-compose up
   ```

## 📝 Sample Data

A sample CSV file is provided in the project. You can test the upload functionality with:

```csv
sku,name,brand,color,size,mrp,price,quantity
TSHIRT-RED-001,Classic Cotton T-Shirt,StreamThreads,Red,M,799,499,20
TSHIRT-BLK-002,Classic Cotton T-Shirt,StreamThreads,Black,L,799,549,12
POLO-GRN-003,Heritage Polo,StreamThreads,Green,XL,1299,999,8
JEANS-BLU-032,Slim Fit Jeans,DenimWorks,Blue,32,1999,1599,15
DRESS-PNK-S,Floral Summer Dress,BloomWear,Pink,S,2499,2199,10
```

Save this as `products.csv` and upload using:
```bash
curl -X POST -F "file=@products.csv" http://localhost:8000/upload
```

## 🏗️ Architecture Highlights

- **Layered Architecture**: Clear separation between Controller, Service, and Repository layers
- **DTO Pattern**: Separate DTOs for API responses
- **Exception Handling**: Custom validation exceptions with detailed error messages
- **Pagination**: Efficient data retrieval for large datasets
- **Transaction Management**: Atomic operations for data consistency
- **Clean Code**: Following SOLID principles and best practices

## 🔍 Validation Rules Explained

1. **Required Fields**: SKU, Name, Brand, MRP, Price must not be empty
2. **Price Validation**: Price must be less than or equal to MRP
3. **Quantity Validation**: Quantity must be non-negative (≥ 0)
4. **Numeric Validation**: MRP, Price, and Quantity must be valid numbers
5. **Duplicate Check**: SKU must be unique across all products

## 🐛 Troubleshooting

### Port Already in Use
If port 8000 is already in use, change it in `application.properties`:
```properties
server.port=8080
```

### File Upload Size Limit
To increase file upload size, modify in `application.properties`:
```properties
spring.servlet.multipart.max-file-size=50MB
spring.servlet.multipart.max-request-size=50MB
```

### Database Connection Issues
Check database configuration and ensure the database service is running.

## 📄 License

This project is created for the Streamoid Backend Intern take-home exercise.

## 👤 Author

[Methari Hari Krishna]

## 📧 Contact

For questions or issues, please contact [harikrishnamethari@gmail.com]