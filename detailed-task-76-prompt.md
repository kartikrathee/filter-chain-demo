# LLM Prompt: Java Servlet Filter Chain Implementation

Please help me create a complete Java Spring Boot application that implements a custom servlet filter integrated with the Spring Security filter chain. Here are the specific requirements:

## What I Need You to Build

I need a working Spring Boot application that demonstrates how to create and register a custom Java Servlet Filter within the Spring Security filter chain. The filter should intercept incoming HTTP requests, perform logging operations, and properly maintain the filter chain execution flow.

## Specific Requirements

### 1. Custom Servlet Filter

Create a custom filter class that:

- Implements the `javax.servlet.Filter` interface
- Overrides the `doFilter()` method to intercept all incoming requests
- Logs custom header information (such as "X-Request-ID" or "X-Custom-Header")
- Logs the following request details:
  - Request URI
  - HTTP method (GET, POST, etc.)
  - Custom header value (if present, or note if missing)
  - Timestamp of the request
- Properly passes control to the next filter using `chain.doFilter(request, response)`
- Includes proper error handling and resource management

### 2. Spring Security Integration

- Register the custom filter as part of the Spring Security filter chain
- Position the filter appropriately (preferably before authentication filters)
- Use Spring Security's `HttpSecurity` configuration to register the filter
- Ensure compatibility with existing Spring Security filters

### 3. Project Configuration

- Set up a complete Spring Boot project structure
- Use Java-based configuration with `@Configuration` classes
- Include all necessary dependencies in Maven (`pom.xml`) or Gradle
- Ensure proper Spring bean registration and dependency injection

### 4. Testing Components

- Create a simple REST controller with test endpoints
- Include endpoints that can be tested with different HTTP methods
- Provide examples that work with and without custom headers

## Technical Implementation Details

Please provide the complete implementation as a single Java class file that includes:

1. **CustomRequestFilter** - The main filter implementation (as inner class or embedded)
2. **SecurityConfig** - Spring Security configuration class (as inner class or embedded)
3. **Main Application Class** - Spring Boot main application class with @SpringBootApplication
4. **TestController** - REST controller with test endpoints (as inner class or embedded)

Additionally provide: 5. **pom.xml** - Maven dependencies configuration 6. **application.properties** - Any necessary application configuration (if needed)

**Important**: All Java code should be consolidated into a single .java file that can be compiled and run as a complete Spring Boot application. Use inner classes, static classes, or any appropriate Java structure to combine all the components into one file.

## Dependencies Required

Include these dependencies in the project:

- Spring Boot Starter Web
- Spring Boot Starter Security
- Spring Boot Starter Logging (SLF4J/Logback)
- Any other necessary dependencies

## Expected Behavior

When I run the application:

1. The custom filter should intercept all incoming HTTP requests
2. It should log request information to the console/logs
3. Requests should continue to their intended endpoints after filtering
4. The application should handle requests both with and without custom headers
5. The filter should work seamlessly with Spring Security

## Testing Examples

Please provide examples of how to test the implementation, such as:

- curl commands to test different scenarios
- Requests with custom headers
- Requests without custom headers
- Different HTTP methods (GET, POST, PUT, DELETE)

## Code Quality Requirements

- Include comprehensive comments explaining the code
- Follow Java and Spring Boot best practices
- Implement proper exception handling
- Use appropriate logging levels and messages
- Ensure thread safety where applicable

## Additional Requests

- Explain how the filter integrates with the Spring Security chain
- Describe the order of execution in the filter chain
- Provide guidance on common pitfalls to avoid
- Include a brief README with setup and running instructions

Please provide a complete, working solution that I can run immediately after setup. The main requirement is that all Java code should be contained in a single .java file that includes all necessary classes (filter, security config, controller, and main application class). Include step-by-step instructions for building and running the application, along with example requests to verify the filter is working correctly.

**Key Requirement**: Consolidate all Java components into one single class file while maintaining proper Spring Boot functionality and filter chain integration.
