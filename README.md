
# TenantSphere – Multi-Tenant SaaS Platform

TenantSphere is a Spring Boot-based multi-tenant SaaS application
that allows multiple organizations to share a single application
while maintaining strict data isolation.

## Technology Stack

- Java 21
- Spring Boot 3.5.7
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- MySQL 8
- Maven
- Swagger / OpenAPI
- Spring Boot Actuator

## Architecture

TenantSphere uses a shared database and shared schema
multi-tenancy architecture.

Each organization is assigned a unique tenant ID.

All tenant-owned records contain a tenant_id foreign key.

The authenticated user's tenant ID is extracted from the JWT.
All customer queries are scoped to that tenant ID.

## Features

- Organization registration
- Automatic tenant creation
- Organization administrator registration
- JWT-based authentication
- BCrypt password encryption
- Role-based authorization
- Tenant-aware customer management
- Cross-tenant data isolation
- Customer CRUD operations
- Request validation
- Global exception handling
- Swagger API documentation
- Actuator health monitoring

## Multi-Tenancy Strategy

Database: Shared MySQL database

Schema: Shared schema

Isolation: tenant_id discriminator

Example:

| customer_id | tenant_id | name |
|---|---|---|
| 1 | 1 | ABC Customer |
| 2 | 1 | XYZ Customer |
| 3 | 2 | Global Customer |

A tenant can access only its own records.

## Project Structure

- config: Application and security configuration
- controller: REST endpoints
- dto: Request and response objects
- entity: JPA entities
- enums: Application enumerations
- exception: Global exception handling
- repository: Database access
- security: JWT and authentication
- service: Business logic

## Database Setup

Create a MySQL database named tenantsphere.

Configure the local MySQL credentials in
src/main/resources/application.properties.

Start the application to create the database tables.

## Running the Application

Requirements:

- Java 21
- Maven
- MySQL 8

Execute:

mvn clean install

mvn spring-boot:run

Application URL:

http://localhost:8080

Swagger:

http://localhost:8080/swagger-ui.html

## API Endpoints

### Authentication

POST /api/auth/register

POST /api/auth/login

### Customer Management

POST /api/customers

GET /api/customers

GET /api/customers/{id}

PUT /api/customers/{id}

DELETE /api/customers/{id}

Customer APIs require JWT authentication.

## Tenant Isolation

Tenant identification is performed using JWT claims.

The tenant ID is never accepted from customer API requests.

Repository methods explicitly include tenant ID conditions.

Requests for records belonging to another tenant
return HTTP 404.
