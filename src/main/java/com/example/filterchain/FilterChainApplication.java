package com.example.filterchain;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Complete Spring Boot application demonstrating custom servlet filter integration
 * with Spring Security filter chain. All components are consolidated into a single file.
 */
@SpringBootApplication
public class FilterChainApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilterChainApplication.class, args);
    }

    /**
     * Custom Servlet Filter that intercepts all incoming HTTP requests
     * and logs custom header information along with request details.
     */
    @Component
    public static class CustomRequestFilter implements Filter {
        
        private static final Logger logger = LoggerFactory.getLogger(CustomRequestFilter.class);
        private static final String CUSTOM_HEADER_NAME = "X-Custom-Header";
        private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        @Override
        public void init(FilterConfig filterConfig) throws ServletException {
            logger.info("CustomRequestFilter initialized");
        }

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {
            
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            
            try {
                // Log request details
                logRequestDetails(httpRequest);
                
                // Continue with the filter chain
                chain.doFilter(request, response);
                
            } catch (Exception e) {
                logger.error("Error in CustomRequestFilter: {}", e.getMessage(), e);
                // Ensure the chain continues even if there's an error
                chain.doFilter(request, response);
            }
        }

        /**
         * Logs detailed information about the incoming request
         */
        private void logRequestDetails(HttpServletRequest request) {
            String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
            String requestUri = request.getRequestURI();
            String httpMethod = request.getMethod();
            String customHeaderValue = request.getHeader(CUSTOM_HEADER_NAME);
            String clientIp = getClientIpAddress(request);
            
            logger.info("=== Custom Filter Request Log ===");
            logger.info("Timestamp: {}", timestamp);
            logger.info("Request URI: {}", requestUri);
            logger.info("HTTP Method: {}", httpMethod);
            logger.info("Client IP: {}", clientIp);
            
            if (customHeaderValue != null && !customHeaderValue.isEmpty()) {
                logger.info("Custom Header '{}': {}", CUSTOM_HEADER_NAME, customHeaderValue);
            } else {
                logger.info("Custom Header '{}': NOT PRESENT", CUSTOM_HEADER_NAME);
            }
            
            // Log additional headers for debugging
            logger.info("User-Agent: {}", request.getHeader("User-Agent"));
            logger.info("Content-Type: {}", request.getHeader("Content-Type"));
            logger.info("================================");
        }

        /**
         * Extracts client IP address from request, handling proxy scenarios
         */
        private String getClientIpAddress(HttpServletRequest request) {
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                return xForwardedFor.split(",")[0].trim();
            }
            
            String xRealIp = request.getHeader("X-Real-IP");
            if (xRealIp != null && !xRealIp.isEmpty()) {
                return xRealIp;
            }
            
            return request.getRemoteAddr();
        }

        @Override
        public void destroy() {
            logger.info("CustomRequestFilter destroyed");
        }
    }

    /**
     * Spring Security configuration that registers the custom filter
     * in the security filter chain before authentication filters.
     */
    @Configuration
    @EnableWebSecurity
    public static class SecurityConfig {

        private final CustomRequestFilter customRequestFilter;

        public SecurityConfig(CustomRequestFilter customRequestFilter) {
            this.customRequestFilter = customRequestFilter;
        }

        /**
         * Configures the security filter chain with custom filter integration
         */
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http
                // Add custom filter before UsernamePasswordAuthenticationFilter
                .addFilterBefore(customRequestFilter, UsernamePasswordAuthenticationFilter.class)
                
                // Configure authorization rules
                .authorizeHttpRequests(authz -> authz
                    .requestMatchers("/api/public/**").permitAll()  // Public endpoints
                    .requestMatchers("/api/test/**").permitAll()    // Test endpoints
                    .requestMatchers("/actuator/**").permitAll()    // Actuator endpoints
                    .anyRequest().authenticated()                   // All other requests require authentication
                )
                
                // Disable CSRF for testing purposes (enable in production)
                .csrf(csrf -> csrf.disable())
                
                // Configure HTTP Basic authentication for protected endpoints
                .httpBasic(httpBasic -> httpBasic.realmName("Filter Chain Demo"));

            return http.build();
        }
    }

    /**
     * REST Controller with various test endpoints to demonstrate
     * filter functionality with different HTTP methods and scenarios.
     */
    @RestController
    @RequestMapping("/api")
    public static class TestController {

        private static final Logger logger = LoggerFactory.getLogger(TestController.class);

        /**
         * Simple GET endpoint for basic testing
         */
        @GetMapping("/test")
        public ResponseEntity<Map<String, Object>> testGet(HttpServletRequest request) {
            logger.info("TestController: GET /api/test endpoint called");
            
            Map<String, Object> response = createResponseMap("GET", request);
            return ResponseEntity.ok(response);
        }

        /**
         * POST endpoint for testing with request body
         */
        @PostMapping("/test")
        public ResponseEntity<Map<String, Object>> testPost(
                @RequestBody(required = false) Map<String, Object> requestBody,
                HttpServletRequest request) {
            
            logger.info("TestController: POST /api/test endpoint called");
            
            Map<String, Object> response = createResponseMap("POST", request);
            response.put("receivedBody", requestBody);
            return ResponseEntity.ok(response);
        }

        /**
         * PUT endpoint for testing updates
         */
        @PutMapping("/test/{id}")
        public ResponseEntity<Map<String, Object>> testPut(
                @PathVariable String id,
                @RequestBody(required = false) Map<String, Object> requestBody,
                HttpServletRequest request) {
            
            logger.info("TestController: PUT /api/test/{} endpoint called", id);
            
            Map<String, Object> response = createResponseMap("PUT", request);
            response.put("id", id);
            response.put("receivedBody", requestBody);
            return ResponseEntity.ok(response);
        }

        /**
         * DELETE endpoint for testing deletions
         */
        @DeleteMapping("/test/{id}")
        public ResponseEntity<Map<String, Object>> testDelete(
                @PathVariable String id,
                HttpServletRequest request) {
            
            logger.info("TestController: DELETE /api/test/{} endpoint called", id);
            
            Map<String, Object> response = createResponseMap("DELETE", request);
            response.put("id", id);
            response.put("message", "Resource deleted successfully");
            return ResponseEntity.ok(response);
        }

        /**
         * Public endpoint that doesn't require authentication
         */
        @GetMapping("/public/info")
        public ResponseEntity<Map<String, Object>> publicInfo(HttpServletRequest request) {
            logger.info("TestController: GET /api/public/info endpoint called");
            
            Map<String, Object> response = createResponseMap("GET", request);
            response.put("message", "This is a public endpoint - no authentication required");
            response.put("filterApplied", "Yes - Custom filter still intercepts this request");
            return ResponseEntity.ok(response);
        }

        /**
         * Endpoint specifically for testing custom headers
         */
        @GetMapping("/test/headers")
        public ResponseEntity<Map<String, Object>> testHeaders(HttpServletRequest request) {
            logger.info("TestController: GET /api/test/headers endpoint called");
            
            Map<String, Object> response = createResponseMap("GET", request);
            
            // Extract and return all custom headers
            Map<String, String> customHeaders = new HashMap<>();
            request.getHeaderNames().asIterator().forEachRemaining(headerName -> {
                if (headerName.toLowerCase().startsWith("x-")) {
                    customHeaders.put(headerName, request.getHeader(headerName));
                }
            });
            
            response.put("customHeaders", customHeaders);
            response.put("message", "Check logs to see filter output for custom headers");
            return ResponseEntity.ok(response);
        }

        /**
         * Creates a standard response map with common request information
         */
        private Map<String, Object> createResponseMap(String method, HttpServletRequest request) {
            Map<String, Object> response = new HashMap<>();
            response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            response.put("method", method);
            response.put("uri", request.getRequestURI());
            response.put("customHeader", request.getHeader("X-Custom-Header"));
            response.put("filterProcessed", true);
            response.put("message", "Request successfully processed through custom filter chain");
            return response;
        }
    }
}
