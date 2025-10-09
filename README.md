# Filter Chain Demo - Spring Boot Custom Servlet Filter

This project demonstrates how to create and integrate a custom Java Servlet Filter with the Spring Security filter chain in a Spring Boot application.

## Overview

The application showcases:

- Custom servlet filter implementation using the Java Servlet API
- Integration with Spring Security filter chain
- Request interception and logging functionality
- Multiple test endpoints for validation
- All Java code consolidated into a single file

## Project Structure

```
filter-chain-demo/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── example/
│       │           └── filterchain/
│       │               └── FilterChainApplication.java    # Single file containing all components
│       └── resources/
│           └── application.properties                     # Application configuration
├── pom.xml                                               # Maven dependencies
├── README.md                                             # This file
├── TESTING_EXAMPLES.md                                   # Comprehensive testing guide
└── build-and-run.bat                                     # Windows build and run script
```

## Components

### FilterChainApplication.java

This single Java file contains all the necessary components:

1. **CustomRequestFilter** - Implements `javax.servlet.Filter`

   - Intercepts all incoming HTTP requests
   - Logs custom header information (X-Custom-Header)
   - Logs request details (URI, method, timestamp, client IP)
   - Properly maintains filter chain execution

2. **SecurityConfig** - Spring Security configuration

   - Registers the custom filter in the security chain
   - Positions filter before authentication filters
   - Configures authorization rules for different endpoints

3. **TestController** - REST controller with test endpoints

   - Multiple endpoints for testing different HTTP methods
   - Public and protected endpoints
   - Custom header testing endpoint

4. **Main Application Class** - Spring Boot application entry point

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- IDE (IntelliJ IDEA, Eclipse, VS Code, etc.)

## Setup and Installation

### 1. Clone or Download the Project

```bash
# If using git
git clone <repository-url>
cd filter-chain-demo

# Or create the project structure manually and copy the files
```

### 2. Build the Project

```bash
mvn clean compile
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

Alternative ways to run:

```bash
# Using Maven wrapper (if available)
./mvnw spring-boot:run

# Or compile and run the JAR
mvn clean package
java -jar target/filter-chain-demo-1.0.0.jar
```

### 4. Verify Application Startup

The application will start on port 8080. You should see logs indicating:

- CustomRequestFilter initialized
- Spring Security configuration loaded
- Tomcat server started on port 8080

## Testing the Application

### Available Endpoints

#### Public Endpoints (No Authentication Required)

- `GET /api/public/info` - Public information endpoint
- `GET /api/test` - Basic test endpoint
- `POST /api/test` - Test endpoint with request body
- `PUT /api/test/{id}` - Test endpoint for updates
- `DELETE /api/test/{id}` - Test endpoint for deletions
- `GET /api/test/headers` - Custom header testing endpoint

#### Protected Endpoints (Authentication Required)

- Any endpoint not matching the public patterns above
- Default credentials: username=`admin`, password=`password`

### Test Commands

#### 1. Basic GET Request (No Custom Header)

```bash
curl -v http://localhost:8080/api/test
```

**Expected Result:**

- Filter logs show "Custom Header 'X-Custom-Header': NOT PRESENT"
- JSON response with request details

#### 2. GET Request with Custom Header

```bash
curl -v -H "X-Custom-Header: test-value-123" http://localhost:8080/api/test
```

**Expected Result:**

- Filter logs show "Custom Header 'X-Custom-Header': test-value-123"
- JSON response includes the custom header value

#### 3. POST Request with Body and Custom Header

```bash
curl -v -X POST \
  -H "Content-Type: application/json" \
  -H "X-Custom-Header: post-test" \
  -d '{"name":"John","action":"create"}' \
  http://localhost:8080/api/test
```

**Expected Result:**

- Filter logs the POST method and custom header
- Response includes the received request body

#### 4. PUT Request with Path Variable

```bash
curl -v -X PUT \
  -H "Content-Type: application/json" \
  -H "X-Custom-Header: update-test" \
  -d '{"name":"Jane","action":"update"}' \
  http://localhost:8080/api/test/123
```

#### 5. DELETE Request

```bash
curl -v -X DELETE \
  -H "X-Custom-Header: delete-test" \
  http://localhost:8080/api/test/456
```

#### 6. Test Multiple Custom Headers

```bash
curl -v \
  -H "X-Custom-Header: primary-header" \
  -H "X-Request-ID: req-12345" \
  -H "X-Client-Version: 1.0.0" \
  http://localhost:8080/api/test/headers
```

#### 7. Public Endpoint Test

```bash
curl -v -H "X-Custom-Header: public-test" http://localhost:8080/api/public/info
```

#### 8. Test Protected Endpoint (with authentication)

```bash
curl -v -u admin:password http://localhost:8080/actuator/health
```

### Expected Filter Behavior

For each request, you should see console output similar to:

```
2024-01-15 10:30:45 - === Custom Filter Request Log ===
2024-01-15 10:30:45 - Timestamp: 2024-01-15 10:30:45
2024-01-15 10:30:45 - Request URI: /api/test
2024-01-15 10:30:45 - HTTP Method: GET
2024-01-15 10:30:45 - Client IP: 127.0.0.1
2024-01-15 10:30:45 - Custom Header 'X-Custom-Header': test-value-123
2024-01-15 10:30:45 - User-Agent: curl/7.68.0
2024-01-15 10:30:45 - Content-Type: null
2024-01-15 10:30:45 - ================================
```

## Filter Integration Details

### How the Filter Integrates with Spring Security

1. **Filter Registration**: The `CustomRequestFilter` is registered as a Spring `@Component`
2. **Chain Positioning**: Added before `UsernamePasswordAuthenticationFilter` in the security chain
3. **Execution Order**:
   - Custom Filter (logs request)
   - Spring Security filters (authentication, authorization)
   - Controller method execution
4. **Chain Continuation**: Uses `chain.doFilter(request, response)` to maintain proper flow

### Filter Chain Order

```
HTTP Request
    ↓
CustomRequestFilter (logs request details)
    ↓
Spring Security Filters (authentication/authorization)
    ↓
DispatcherServlet
    ↓
Controller Method
    ↓
HTTP Response
```

## Configuration Details

### Application Properties

- **Port**: 8080 (configurable)
- **Logging**: INFO level for application, DEBUG for Spring Security
- **Security**: Default user credentials (admin/password)
- **Actuator**: Health and metrics endpoints enabled

### Security Configuration

- Public endpoints: `/api/public/**`, `/api/test/**`
- Protected endpoints: All others require authentication
- CSRF disabled for testing (enable in production)
- HTTP Basic authentication enabled

## Common Pitfalls and Solutions

### 1. Filter Not Executing

**Problem**: Custom filter doesn't seem to intercept requests
**Solution**: Ensure the filter is annotated with `@Component` and properly registered in SecurityConfig

### 2. Filter Chain Broken

**Problem**: Requests don't reach controllers
**Solution**: Always call `chain.doFilter(request, response)` in the filter's doFilter method

### 3. Authentication Issues

**Problem**: Can't access protected endpoints
**Solution**: Use correct credentials (admin/password) or test with public endpoints

### 4. Logging Not Visible

**Problem**: Filter logs don't appear in console
**Solution**: Check logging configuration in application.properties

### 5. Port Already in Use

**Problem**: Application fails to start due to port conflict
**Solution**: Change port in application.properties or stop other services using port 8080

## Troubleshooting

### Check Application Status

```bash
# Health check
curl http://localhost:8080/actuator/health

# Application info
curl http://localhost:8080/actuator/info
```

### View Logs

The application logs will show:

- Filter initialization
- Request processing details
- Spring Security debug information
- Controller method executions

### Common Issues

1. **Java Version**: Ensure Java 17+ is installed
2. **Maven**: Verify Maven is properly configured
3. **Dependencies**: Run `mvn dependency:resolve` to check dependencies
4. **Port Conflicts**: Use `netstat -an | grep 8080` to check port usage

## Production Considerations

When deploying to production:

1. **Enable CSRF Protection**: Remove `.csrf(csrf -> csrf.disable())`
2. **Secure Credentials**: Use proper authentication mechanisms
3. **Logging Levels**: Reduce logging verbosity
4. **Error Handling**: Add comprehensive error handling
5. **Performance**: Consider filter performance impact
6. **Security Headers**: Add security headers in the filter
7. **Rate Limiting**: Implement rate limiting if needed

## Extending the Application

### Adding More Filters

```java
// Add additional filters to the security chain
http.addFilterBefore(customFilter1, UsernamePasswordAuthenticationFilter.class)
    .addFilterAfter(customFilter2, CustomRequestFilter.class);
```

### Custom Header Configuration

Modify the `CUSTOM_HEADER_NAME` constant in `CustomRequestFilter` to use different headers.

### Database Integration

Add Spring Data JPA dependencies and entities for persistent logging.

### Metrics and Monitoring

Integrate with Micrometer for detailed metrics collection.

## License

This project is for educational purposes and demonstrates Spring Boot filter integration concepts.
