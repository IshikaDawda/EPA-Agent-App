# EPA Agent Microservices Application

A complete Java-based microservices application demonstrating realistic latency patterns, including a service with degrading performance that recovers after 5 hours.

## Architecture

This application consists of 5 services:

1. **Eureka Server** (Port 8761) - Service discovery and registration
2. **API Gateway** (Port 8080) - Single entry point for all microservices
3. **Service M1** (Port 8081) - Product management service with normal latency
4. **Service M2** (Port 8082) - Order management service with **degrading latency** (increases over 5 hours, then recovers)
5. **Service M3** (Port 8083) - Transaction service with database-heavy operations and external API calls

## Key Features

### Service M2 - Degrading Latency Simulation
- **No Thread.sleep()**: Uses CPU-intensive operations (prime calculations, math operations, string processing)
- **5-hour degradation cycle**: Latency increases linearly for 5 hours
- **Automatic recovery**: Returns to normal performance after 5 hours
- **10-hour cycle**: Complete cycle is 5 hours degradation + 5 hours normal performance
- **Real-time monitoring**: Check `/api/orders/latency-status` endpoint

### Service M3 - Database & Network Latency
- Complex database queries with joins and aggregations
- External HTTP calls using Feign client
- Transaction analytics with multiple DB operations
- High latency due to actual work, not artificial delays

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- curl or Postman (for testing)

## Quick Start

### Option 1: Build and Run All Services

```bash
# Build all services
mvn clean install

# Start services in separate terminals (in order):

# Terminal 1 - Eureka Server
cd eureka-server
mvn spring-boot:run

# Terminal 2 - API Gateway (wait 30 seconds after Eureka)
cd api-gateway
mvn spring-boot:run

# Terminal 3 - Service M1 (wait 30 seconds after Gateway)
cd service-m1
mvn spring-boot:run

# Terminal 4 - Service M2 (wait 30 seconds after M1)
cd service-m2
mvn spring-boot:run

# Terminal 5 - Service M3 (wait 30 seconds after M2)
cd service-m3
mvn spring-boot:run
```

### Option 2: Use the Startup Script

```bash
# Make the script executable
chmod +x start-all.sh

# Start all services
./start-all.sh
```

## Accessing the Services

### Eureka Dashboard
- URL: http://localhost:8761
- View all registered services and their health status

### API Gateway
All services are accessible through the gateway at `http://localhost:8080`

### Direct Service Access (for testing)
- Service M1: http://localhost:8081
- Service M2: http://localhost:8082
- Service M3: http://localhost:8083

## API Endpoints

### Service M1 - Products (via Gateway: http://localhost:8080/m1)

```bash
# Get all products
curl http://localhost:8080/m1/api/products

# Get product by ID
curl http://localhost:8080/m1/api/products/1

# Search products
curl "http://localhost:8080/m1/api/products/search?name=laptop"

# Get products by price range
curl "http://localhost:8080/m1/api/products/price-range?minPrice=50&maxPrice=500"

# Get low stock products
curl "http://localhost:8080/m1/api/products/low-stock?threshold=50"

# Health check
curl http://localhost:8080/m1/api/products/health
```

### Service M2 - Orders with Degrading Latency (via Gateway: http://localhost:8080/m2)

```bash
# Get all orders (latency increases over time!)
curl http://localhost:8080/m2/api/orders

# Get order by ID
curl http://localhost:8080/m2/api/orders/1

# Get order by order number
curl http://localhost:8080/m2/api/orders/number/ORD-2024-001

# Get orders by status
curl http://localhost:8080/m2/api/orders/status/PENDING

# Get orders by customer email
curl "http://localhost:8080/m2/api/orders/customer/john.doe@example.com"

# Check latency status (IMPORTANT!)
curl http://localhost:8080/m2/api/orders/latency-status

# Health check with latency info
curl http://localhost:8080/m2/api/orders/health

# Create order
curl -X POST http://localhost:8080/m2/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orderNumber": "ORD-2024-NEW",
    "customerName": "Test User",
    "customerEmail": "test@example.com",
    "amount": 199.99,
    "status": "PENDING"
  }'
```

### Service M3 - Transactions with Heavy DB Operations (via Gateway: http://localhost:8080/m3)

```bash
# Get all transactions (multiple DB queries)
curl http://localhost:8080/m3/api/transactions

# Get transaction by ID
curl http://localhost:8080/m3/api/transactions/1

# Get account transactions with analysis (HEAVY query)
curl http://localhost:8080/m3/api/transactions/account/1001/analysis

# Get transaction with external data (includes HTTP call - HIGH LATENCY)
curl http://localhost:8080/m3/api/transactions/1/with-external-data

# Get account analytics (VERY HEAVY - multiple queries + aggregations)
curl "http://localhost:8080/m3/api/transactions/account/1001/analytics?days=30"

# Get large transactions with external validation (DB + HTTP call)
curl "http://localhost:8080/m3/api/transactions/large-transactions?threshold=1000"

# Get spending by category
curl "http://localhost:8080/m3/api/transactions/account/1001/spending-by-category?days=30"

# Health check
curl http://localhost:8080/m3/api/transactions/health
```

## H2 Database Consoles

Each service has an embedded H2 database accessible via browser:

- Service M1: http://localhost:8081/h2-console
  - JDBC URL: `jdbc:h2:mem:m1db`
  - Username: `sa`
  - Password: (leave empty)

- Service M2: http://localhost:8082/h2-console
  - JDBC URL: `jdbc:h2:mem:m2db`
  - Username: `sa`
  - Password: (leave empty)

- Service M3: http://localhost:8083/h2-console
  - JDBC URL: `jdbc:h2:mem:m3db`
  - Username: `sa`
  - Password: (leave empty)

## Understanding M2 Latency Behavior

Service M2 simulates a real-world scenario where a service gradually degrades and then recovers:

### Latency Phases:
1. **Hours 0-5**: Degradation Phase
   - Latency increases linearly from baseline to 10x baseline
   - CPU-intensive operations scale up gradually
   - Simulates memory leaks, connection pool exhaustion, etc.

2. **Hours 5-10**: Recovery Phase
   - Service returns to normal performance
   - Simulates service restart, cache clear, or auto-recovery

3. **Hours 10+**: Cycle Repeats
   - The pattern repeats indefinitely

### Monitoring M2 Latency:
```bash
# Check current latency status
curl http://localhost:8082/api/orders/latency-status

# Example output:
# {
#   "latency_status": "Phase: DEGRADING | Elapsed: 2h 15m | Degradation: 45.0% | Cycle: 2/10 hours",
#   "note": "Latency increases over 5 hours and recovers in the next 5 hours cycle"
# }
```

### Testing M2 Over Time:
```bash
# Run this command multiple times over several minutes/hours
# You'll notice the response time increasing
time curl http://localhost:8082/api/orders

# Compare with M1 (stable performance)
time curl http://localhost:8081/api/products
```

## Latency Simulation Techniques

### Service M2 (No Thread.sleep)
- Prime number calculations
- String manipulation and reversal
- Mathematical operations (sqrt, pow, sin)
- List operations (add/remove)
- Hash calculations
- All operations scale with degradation level

### Service M3
- Complex SQL queries with JOINs
- Database aggregations (COUNT, SUM, GROUP BY)
- Multiple sequential database calls
- External HTTP calls via Feign client
- Data processing and transformation

## Project Structure

```
EPA-Agent-App/
├── pom.xml                 # Parent POM
├── eureka-server/          # Service Discovery
├── api-gateway/            # API Gateway
├── service-m1/             # Product Service
├── service-m2/             # Order Service (Degrading)
├── service-m3/             # Transaction Service (Heavy DB)
├── start-all.sh            # Startup script
├── stop-all.sh             # Shutdown script
└── README.md               # This file
```

## Testing Recommendations

### 1. Test Normal Operations
```bash
# Test M1 (should be consistently fast)
for i in {1..10}; do
  time curl -s http://localhost:8080/m1/api/products > /dev/null
done
```

### 2. Test M2 Degradation
```bash
# Run immediately after startup
time curl http://localhost:8080/m2/api/orders

# Run after 1 hour (noticeable delay)
time curl http://localhost:8080/m2/api/orders

# Run after 3 hours (significant delay)
time curl http://localhost:8080/m2/api/orders

# Run after 6 hours (back to normal)
time curl http://localhost:8080/m2/api/orders
```

### 3. Test M3 Heavy Operations
```bash
# Light operation
time curl http://localhost:8080/m3/api/transactions/1

# Heavy operation (multiple DB queries)
time curl http://localhost:8080/m3/api/transactions/account/1001/analytics

# Very heavy (DB + external HTTP call)
time curl http://localhost:8080/m3/api/transactions/1/with-external-data
```

### 4. Load Testing (Optional)
```bash
# Install Apache Bench
# brew install httpd (macOS)

# Test M2 under load
ab -n 100 -c 10 http://localhost:8080/m2/api/orders

# Compare with M1
ab -n 100 -c 10 http://localhost:8080/m1/api/products
```

## Troubleshooting

### Services Not Starting
1. Check Java version: `java -version` (should be 17+)
2. Check Maven version: `mvn -version` (should be 3.6+)
3. Ensure ports are free: 8080, 8081, 8082, 8083, 8761

### Services Not Registering with Eureka
1. Wait 30-60 seconds after starting each service
2. Check Eureka dashboard: http://localhost:8761
3. Check service logs for connection errors

### M2 Not Showing Latency
1. The degradation is gradual - wait a few minutes
2. Check latency status: `curl http://localhost:8082/api/orders/latency-status`
3. Try multiple concurrent requests to see more impact

### M3 External Calls Failing
- External service (jsonplaceholder.typicode.com) must be accessible
- Check internet connectivity
- Service will return error in response but not crash

## Stopping Services

### Option 1: Manual Stop
Press `Ctrl+C` in each terminal window

### Option 2: Use Stop Script
```bash
./stop-all.sh
```

### Option 3: Kill by Port
```bash
# macOS/Linux
lsof -ti:8761 | xargs kill -9  # Eureka
lsof -ti:8080 | xargs kill -9  # Gateway
lsof -ti:8081 | xargs kill -9  # M1
lsof -ti:8082 | xargs kill -9  # M2
lsof -ti:8083 | xargs kill -9  # M3
```

## Technical Details

### Technology Stack
- **Spring Boot 3.2.0**
- **Spring Cloud 2023.0.0**
- **Spring Cloud Netflix Eureka**
- **Spring Cloud Gateway**
- **Spring Cloud OpenFeign**
- **Spring Data JPA**
- **H2 Database**
- **Java 17**

### Latency Implementation
Service M2 uses a `LatencySimulator` component that:
- Calculates elapsed time since service start
- Determines current cycle position (0-10 hours)
- Scales CPU-intensive operations based on degradation factor
- Provides real-time status information

No artificial delays (`Thread.sleep`) are used - all latency is from actual CPU work.

## Use Cases

This application is ideal for:
- Testing APM (Application Performance Monitoring) tools
- Demonstrating service degradation patterns
- Load testing and stress testing
- Microservices architecture training
- Observability and monitoring demonstrations
- Circuit breaker and resilience pattern testing

## License

This is a demo application for educational and testing purposes.

## Support

For issues or questions, please check:
1. Service logs for error messages
2. Eureka dashboard for service registration
3. H2 consoles for database state
4. Port availability (lsof -i :<port>)
