# User Management Service

A Spring Boot application that provides REST APIs for user management operations.

## Prerequisites

- Java 25 or higher
- Maven
- Docker (optional)

Note: If you have `jq` installed, JSON responses will be automatically formatted. If not, raw JSON will be displayed.

## Quick Start

1. Clone the repository:

```bash
git clone https://github.com/khadkapratikchha-bit/user-management-service.git
cd user-management-service
```

2. Make the run script executable:

```bash
chmod +x run.sh
```

3. Start the application (choose one method):

   **Using Java/Maven:**

   ```bash
   ./run.sh java
   ```

   **Using Docker:**

   ```bash
   ./run.sh build
   ./run.sh docker
   ```

## Available Commands

The `run.sh` script provides several commands to manage the application and test APIs:

### Application Management

```bash
./run.sh java        # Run with Java/Maven
./run.sh docker      # Run with Docker
./run.sh build      # Build Docker image
./run.sh stop       # Stop Docker container
./run.sh help       # Show help message
```

### API Testing

```bash
./run.sh test-api    # Run all API tests
./run.sh create-user # Create a new user
./run.sh get-user    # Get user by ID
./run.sh update-user # Update user email
./run.sh delete-user # Delete user by ID
```

## API Endpoints

All endpoints are prefixed with `/users/api/v1`

### Create User

```bash
POST /
Content-Type: application/json

{
    "name": "John Doe",
    "email": "john@example.com"
}
```

### Get User

```bash
GET /{id}
```

### Update User Email

```bash
PUT /{id}/email
Content-Type: application/json

{
    "name": "John Doe",
    "email": "new.email@example.com"
}
```

### Delete User

```bash
DELETE /{id}
```

The project includes both unit tests and integration tests.

```bash
# Run all tests
./mvnw test
```

## Docker Support

The application can be containerized using Docker. The provided Dockerfile uses a multi-stage build process to create an optimized image.

### Building the Image

```bash
./run.sh build
```

### Running the Container

```bash
./run.sh docker
```

The application will be accessible at http://localhost:8080/users/api/v1

## Development

The project uses:

- Java 25
- Spring Boot 3.5.7
- Spring Data JPA
- H2 Database
- Jakarta Validation
