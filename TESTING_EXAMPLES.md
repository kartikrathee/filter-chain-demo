# Testing Examples - Filter Chain Demo

This document provides comprehensive testing examples for the Spring Boot Custom Servlet Filter application.

## Quick Test Summary

### Basic Tests

```bash
# 1. Simple GET request (no custom header)
curl http://localhost:8080/api/test

# 2. GET request with custom header
curl -H "X-Custom-Header: test-123" http://localhost:8080/api/test

# 3. POST request with JSON body
curl -X POST -H "Content-Type: application/json" -H "X-Custom-Header: post-test" -d '{"key":"value"}' http://localhost:8080/api/test

# 4. Public endpoint test
curl -H "X-Custom-Header: public-test" http://localhost:8080/api/public/info

# 5. Multiple custom headers test
curl -H "X-Custom-Header: primary" -H "X-Request-ID: 12345" http://localhost:8080/api/test/headers
```

## Detailed Test Scenarios

### Scenario 1: Basic Filter Functionality

**Test**: Verify filter intercepts requests and logs appropriately

```bash
# Request without custom header
curl -v http://localhost:8080/api/test
```

**Expected Console Output:**

```
=== Custom Filter Request Log ===
Timestamp: 2024-01-15 10:30:45
Request URI: /api/test
HTTP Method: GET
Client IP: 127.0.0.1
Custom Header 'X-Custom-Header': NOT PRESENT
User-Agent: curl/7.68.0
Content-Type: null
================================
```

**Expected JSON Response:**

```json
{
  "timestamp": "2024-01-15 10:30:45",
  "method": "GET",
  "uri": "/api/test",
  "customHeader": null,
  "filterProcessed": true,
  "message": "Request successfully processed through custom filter chain"
}
```

### Scenario 2: Custom Header Logging

**Test**: Verify custom header detection and logging

```bash
# Request with custom header
curl -v -H "X-Custom-Header: my-test-value" http://localhost:8080/api/test
```

**Expected Console Output:**

```
=== Custom Filter Request Log ===
Timestamp: 2024-01-15 10:31:15
Request URI: /api/test
HTTP Method: GET
Client IP: 127.0.0.1
Custom Header 'X-Custom-Header': my-test-value
User-Agent: curl/7.68.0
Content-Type: null
================================
```

**Expected JSON Response:**

```json
{
  "timestamp": "2024-01-15 10:31:15",
  "method": "GET",
  "uri": "/api/test",
  "customHeader": "my-test-value",
  "filterProcessed": true,
  "message": "Request successfully processed through custom filter chain"
}
```

### Scenario 3: POST Request with Body

**Test**: Verify filter works with POST requests containing JSON body

```bash
curl -v -X POST \
  -H "Content-Type: application/json" \
  -H "X-Custom-Header: post-operation" \
  -d '{"name":"John Doe","operation":"create","data":{"id":123,"active":true}}' \
  http://localhost:8080/api/test
```

**Expected Console Output:**

```
=== Custom Filter Request Log ===
Timestamp: 2024-01-15 10:32:00
Request URI: /api/test
HTTP Method: POST
Client IP: 127.0.0.1
Custom Header 'X-Custom-Header': post-operation
User-Agent: curl/7.68.0
Content-Type: application/json
================================
```

**Expected JSON Response:**

```json
{
  "timestamp": "2024-01-15 10:32:00",
  "method": "POST",
  "uri": "/api/test",
  "customHeader": "post-operation",
  "filterProcessed": true,
  "message": "Request successfully processed through custom filter chain",
  "receivedBody": {
    "name": "John Doe",
    "operation": "create",
    "data": {
      "id": 123,
      "active": true
    }
  }
}
```

### Scenario 4: Different HTTP Methods

**Test**: Verify filter works with various HTTP methods

```bash
# PUT request
curl -v -X PUT \
  -H "Content-Type: application/json" \
  -H "X-Custom-Header: update-operation" \
  -d '{"name":"Jane Smith","status":"updated"}' \
  http://localhost:8080/api/test/456

# DELETE request
curl -v -X DELETE \
  -H "X-Custom-Header: delete-operation" \
  http://localhost:8080/api/test/789
```

**Expected Behavior:**

- Filter logs show correct HTTP method (PUT/DELETE)
- Custom headers are properly logged
- Requests reach the appropriate controller methods

### Scenario 5: Multiple Custom Headers

**Test**: Verify filter logs multiple custom headers

```bash
curl -v \
  -H "X-Custom-Header: primary-header" \
  -H "X-Request-ID: req-98765" \
  -H "X-Client-Version: 2.1.0" \
  -H "X-Trace-ID: trace-abc123" \
  http://localhost:8080/api/test/headers
```

**Expected JSON Response:**

```json
{
  "timestamp": "2024-01-15 10:33:30",
  "method": "GET",
  "uri": "/api/test/headers",
  "customHeader": "primary-header",
  "filterProcessed": true,
  "message": "Check logs to see filter output for custom headers",
  "customHeaders": {
    "X-Custom-Header": "primary-header",
    "X-Request-ID": "req-98765",
    "X-Client-Version": "2.1.0",
    "X-Trace-ID": "trace-abc123"
  }
}
```

### Scenario 6: Public vs Protected Endpoints

**Test**: Verify filter works on both public and protected endpoints

```bash
# Public endpoint (no authentication required)
curl -v -H "X-Custom-Header: public-access" http://localhost:8080/api/public/info

# Protected endpoint (authentication required)
curl -v -u admin:password -H "X-Custom-Header: protected-access" http://localhost:8080/actuator/health
```

**Expected Behavior:**

- Filter intercepts both public and protected requests
- Public endpoints return responses without authentication
- Protected endpoints require valid credentials

### Scenario 7: Error Handling

**Test**: Verify filter handles errors gracefully

```bash
# Request to non-existent endpoint
curl -v -H "X-Custom-Header: error-test" http://localhost:8080/api/nonexistent

# Request with malformed JSON
curl -v -X POST \
  -H "Content-Type: application/json" \
  -H "X-Custom-Header: malformed-json" \
  -d '{"invalid": json}' \
  http://localhost:8080/api/test
```

**Expected Behavior:**

- Filter still logs request details
- Application handles errors appropriately
- Filter chain continues even with errors

## Performance Testing

### Load Testing with Multiple Requests

```bash
# Simple load test using curl in a loop
for i in {1..10}; do
  curl -H "X-Custom-Header: load-test-$i" http://localhost:8080/api/test &
done
wait
```

### Concurrent Request Testing

```bash
# Test concurrent requests with different headers
curl -H "X-Custom-Header: concurrent-1" http://localhost:8080/api/test &
curl -H "X-Custom-Header: concurrent-2" http://localhost:8080/api/test &
curl -H "X-Custom-Header: concurrent-3" http://localhost:8080/api/test &
wait
```

## Advanced Testing Scenarios

### Scenario 8: Large Header Values

**Test**: Verify filter handles large header values

```bash
# Large header value test
LARGE_HEADER=$(python3 -c "print('x' * 1000)")
curl -H "X-Custom-Header: $LARGE_HEADER" http://localhost:8080/api/test
```

### Scenario 9: Special Characters in Headers

**Test**: Verify filter handles special characters

```bash
# Special characters in header
curl -H "X-Custom-Header: test-with-special-chars-!@#$%^&*()" http://localhost:8080/api/test

# Unicode characters
curl -H "X-Custom-Header: test-unicode-αβγδε" http://localhost:8080/api/test
```

### Scenario 10: Empty and Null Headers

**Test**: Verify filter handles edge cases

```bash
# Empty header value
curl -H "X-Custom-Header: " http://localhost:8080/api/test

# Header with only spaces
curl -H "X-Custom-Header:    " http://localhost:8080/api/test
```

## Automated Testing Script

Create a shell script for automated testing:

```bash
#!/bin/bash
# test-filter-chain.sh

echo "Starting Filter Chain Tests..."

BASE_URL="http://localhost:8080"

# Test 1: Basic GET request
echo "Test 1: Basic GET request"
curl -s "$BASE_URL/api/test" | jq .

# Test 2: GET with custom header
echo "Test 2: GET with custom header"
curl -s -H "X-Custom-Header: automated-test" "$BASE_URL/api/test" | jq .

# Test 3: POST with JSON
echo "Test 3: POST with JSON"
curl -s -X POST \
  -H "Content-Type: application/json" \
  -H "X-Custom-Header: post-test" \
  -d '{"test":"automated"}' \
  "$BASE_URL/api/test" | jq .

# Test 4: Public endpoint
echo "Test 4: Public endpoint"
curl -s -H "X-Custom-Header: public-test" "$BASE_URL/api/public/info" | jq .

# Test 5: Multiple headers
echo "Test 5: Multiple headers"
curl -s \
  -H "X-Custom-Header: multi-test" \
  -H "X-Request-ID: auto-123" \
  "$BASE_URL/api/test/headers" | jq .

echo "All tests completed!"
```

## Validation Checklist

After running tests, verify:

- [ ] Filter logs appear in console for each request
- [ ] Custom headers are properly detected and logged
- [ ] Requests without custom headers show "NOT PRESENT"
- [ ] All HTTP methods (GET, POST, PUT, DELETE) work correctly
- [ ] Public endpoints don't require authentication
- [ ] Protected endpoints require valid credentials
- [ ] JSON responses include expected fields
- [ ] Filter doesn't break the request/response flow
- [ ] Error scenarios are handled gracefully
- [ ] Performance is acceptable under load

## Troubleshooting Test Issues

### Common Test Problems

1. **Connection Refused**

   - Ensure application is running on port 8080
   - Check if port is available: `netstat -an | grep 8080`

2. **Filter Logs Not Appearing**

   - Check logging configuration in application.properties
   - Verify log level is set to INFO or DEBUG

3. **Authentication Failures**

   - Use correct credentials: admin/password
   - Test with public endpoints first

4. **JSON Parsing Errors**

   - Ensure Content-Type header is set for POST/PUT requests
   - Validate JSON syntax

5. **Unexpected Responses**
   - Check application logs for errors
   - Verify endpoint URLs are correct

### Debug Commands

```bash
# Check if application is running
curl -I http://localhost:8080/actuator/health

# View application info
curl http://localhost:8080/actuator/info

# Test with verbose output
curl -v -H "X-Custom-Header: debug-test" http://localhost:8080/api/test
```

This comprehensive testing guide ensures the custom servlet filter is working correctly in all scenarios and integrates properly with the Spring Security filter chain.
