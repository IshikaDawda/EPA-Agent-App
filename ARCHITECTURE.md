# EPA Agent Microservices Architecture

## System Overview

This application demonstrates a microservices architecture with Eureka service discovery, API Gateway routing, and three business services (M1, M2, M3).

## Architecture Diagram

```
                                  ┌─────────────────────────┐
                                  │   Eureka Dashboard      │
                                  │   http://localhost:8761 │
                                  │                         │
                                  │   - View all services   │
                                  │   - Monitor health      │
                                  │   - Check registrations │
                                  └────────────┬────────────┘
                                               │
                                               │ Service Registry
                                               │
┌────────────┐                  ┌──────────────▼─────────────┐
│            │                  │      Eureka Server          │
│  External  │                  │      (Port 8761)            │
│  Clients   │                  │                             │
│            │                  │  - Service Discovery        │
└─────┬──────┘                  │  - Health Monitoring        │
      │                         │  - Load Balancer Registry   │
      │                         └──────────────┬──────────────┘
      │                                        │
      │ HTTP Requests                          │ Fetch Registry
      │                                        │
      │                         ┌──────────────▼──────────────┐
      │                         │      API Gateway            │
      └────────────────────────▶│      (Port 8080)            │
                                │                             │
                                │  Routes:                    │
                                │  /m1/** → SERVICE-M1        │
                                │  /m2/** → SERVICE-M2        │
                                │  /m3/** → SERVICE-M3        │
                                │                             │
                                │  Features:                  │
                                │  - Load Balancing (lb://)   │
                                │  - Service Discovery        │
                                │  - Path Routing             │
                                └─────┬─────┬─────┬───────────┘
                                      │     │     │
                    ┌─────────────────┘     │     └─────────────────┐
                    │                       │                       │
          ┌─────────▼─────────┐   ┌────────▼────────┐   ┌─────────▼─────────┐
          │   Service M1      │   │   Service M2    │   │   Service M3      │
          │   (Port 8081)     │   │   (Port 8082)   │   │   (Port 8083)     │
          │                   │   │                 │   │                   │
          │  Products Service │   │  Orders Service │   │ Transactions      │
          │                   │   │                 │   │ Service           │
          │  - CRUD Products  │   │  - CRUD Orders  │   │                   │
          │  - Search         │   │  - Degrading    │   │  - Heavy DB Ops   │
          │  - Fast Response  │   │    Performance  │   │  - External API   │
          │                   │   │  - Latency      │   │    Calls          │
          │                   │   │    Monitoring   │   │                   │
          └───────────────────┘   └─────────────────┘   └───────────────────┘
                  │                       │                       │
                  │                       │                       │
                  └───────────┬───────────┴───────────┬───────────┘
                              │                       │
                              │   Register with       │
                              │   Eureka & Send       │
                              │   Heartbeats          │
                              │                       │
                              └───────────────────────┘
```

## Components

### 1. Eureka Server (Port 8761)
**Purpose**: Service Discovery and Registry

**Responsibilities**:
- Maintains registry of all microservices
- Receives heartbeats from services
- Provides service location to API Gateway
- Exposes dashboard for monitoring

**JAR File**: `eureka-server/target/eureka-server-1.0.0.jar`

**Start Command**:
```bash
java -jar eureka-server/target/eureka-server-1.0.0.jar
```

**Dashboard**: http://localhost:8761

### 2. API Gateway (Port 8080)
**Purpose**: Single entry point for all client requests

**Responsibilities**:
- Routes requests to appropriate services
- Load balances across service instances
- Service discovery via Eureka
- Path-based routing with StripPrefix

**JAR File**: `api-gateway/target/api-gateway-1.0.0.jar`

**Start Command**:
```bash
java -jar api-gateway/target/api-gateway-1.0.0.jar
```

**Routes**:
- `/m1/**` → Service M1 (Products)
- `/m2/**` → Service M2 (Orders)
- `/m3/**` → Service M3 (Transactions)

### 3. Service M1 - Products (Port 8081)
**Purpose**: Product management service

**Features**:
- Create, Read, Update, Delete products
- Search products by name/category
- Fast, consistent response times
- H2 in-memory database

**JAR File**: `service-m1/target/service-m1-1.0.0.jar`

**Start Command**:
```bash
java -jar service-m1/target/service-m1-1.0.0.jar
```

**Access via Gateway**: http://localhost:8080/m1/api/products

### 4. Service M2 - Orders (Port 8082)
**Purpose**: Order management with degrading performance

**Features**:
- Create, Read, Update, Delete orders
- Filter orders by status
- **Special**: Performance degrades over time (first 5 hours)
- Latency monitoring endpoint
- H2 in-memory database

**JAR File**: `service-m2/target/service-m2-1.0.0.jar`

**Start Command**:
```bash
java -jar service-m2/target/service-m2-1.0.0.jar
```

**Access via Gateway**: http://localhost:8080/m2/api/orders

**Monitoring**: http://localhost:8082/api/orders/latency-status

### 5. Service M3 - Transactions (Port 8083)
**Purpose**: Transaction processing with varying workloads

**Features**:
- Create, Read, Update, Delete transactions
- Heavy database operations (multiple queries)
- External API calls (JSONPlaceholder)
- Account analysis with complex queries
- H2 in-memory database
- OpenFeign for external API

**JAR File**: `service-m3/target/service-m3-1.0.0.jar`

**Start Command**:
```bash
java -jar service-m3/target/service-m3-1.0.0.jar
```

**Access via Gateway**: http://localhost:8080/m3/api/transactions

## Service Discovery Flow

### 1. Service Registration
```
Service M1/M2/M3 starts
       │
       ├─ Reads eureka.client.service-url.defaultZone
       ├─ Connects to Eureka Server (http://localhost:8761/eureka/)
       ├─ Registers with service name (service-m1, service-m2, service-m3)
       ├─ Sends instance info (IP, port, health URL)
       └─ Sends heartbeat every 30 seconds
```

### 2. Gateway Service Discovery
```
API Gateway starts
       │
       ├─ Connects to Eureka Server
       ├─ Fetches service registry
       ├─ Caches service locations
       ├─ Refreshes registry periodically
       └─ Updates routes with current service instances
```

### 3. Client Request Flow
```
Client Request: GET http://localhost:8080/m1/api/products
       │
       ├─ API Gateway receives request
       ├─ Matches route: /m1/** → uri: lb://service-m1
       ├─ StripPrefix=1 removes /m1 from path
       ├─ Looks up service-m1 in Eureka registry
       ├─ Gets instance: http://localhost:8081
       ├─ Load balancer selects instance (if multiple)
       ├─ Forwards to: http://localhost:8081/api/products
       ├─ Service M1 processes request
       └─ Response returned to client
```

## Accessing Services

### ✅ CORRECT Method: Through API Gateway

All client applications MUST access services through the API Gateway:

```bash
# Service M1 - Products
curl http://localhost:8080/m1/api/products

# Service M2 - Orders
curl http://localhost:8080/m2/api/orders

# Service M3 - Transactions
curl http://localhost:8080/m3/api/transactions
```

**Benefits**:
- ✓ Service discovery - Gateway finds services automatically
- ✓ Load balancing - Distributes load across instances
- ✓ Centralized routing - Single entry point
- ✓ Resilience - Services can move without client changes
- ✓ Monitoring - Centralized traffic control

### ❌ INCORRECT Method: Direct Access

Do NOT access services directly in production:

```bash
# ❌ Don't do this in production
curl http://localhost:8081/api/products
curl http://localhost:8082/api/orders
curl http://localhost:8083/api/transactions
```

**Why avoid?**
- ✗ Bypasses load balancing
- ✗ Hardcodes service locations
- ✗ No service discovery
- ✗ Breaks microservices principles

**Exception**: Direct access is OK for:
- Local debugging
- Health monitoring
- Development testing
- Troubleshooting

## Running the Application

### Quick Start (All Services)
```bash
# Start all services with java -jar
./start-all.sh

# Services will start in this order:
# 1. Eureka Server (wait 30s)
# 2. API Gateway (wait 20s)
# 3. Service M1 (wait 15s)
# 4. Service M2 (wait 15s)
# 5. Service M3 (wait 15s)
```

### Individual Services
```bash
# Reference for individual startup
./run-services.sh

# Or manually:
java -jar eureka-server/target/eureka-server-1.0.0.jar
java -jar api-gateway/target/api-gateway-1.0.0.jar
java -jar service-m1/target/service-m1-1.0.0.jar
java -jar service-m2/target/service-m2-1.0.0.jar
java -jar service-m3/target/service-m3-1.0.0.jar
```

### Stopping Services
```bash
./stop-all.sh
```

### Testing APIs
```bash
# Test all services through API Gateway
./test-apis.sh
```

## Monitoring

### Eureka Dashboard
```
http://localhost:8761
```

View:
- All registered services
- Service health status (UP/DOWN)
- Instance information (IP, port)
- Available zones
- Service metadata

### Service Health Checks

Through API Gateway (recommended):
```bash
curl http://localhost:8080/m1/api/products/health
curl http://localhost:8080/m2/api/orders/health
curl http://localhost:8080/m3/api/transactions/health
```

Direct (for monitoring only):
```bash
curl http://localhost:8081/api/products/health
curl http://localhost:8082/api/orders/health
curl http://localhost:8083/api/transactions/health
```

### Service Logs
```bash
tail -f logs/Eureka-Server.log
tail -f logs/API-Gateway.log
tail -f logs/Service-M1.log
tail -f logs/Service-M2.log
tail -f logs/Service-M3.log
```

## Load Balancing

The API Gateway uses Spring Cloud LoadBalancer with Eureka integration:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: service-m1
          uri: lb://service-m1  # lb:// enables load balancing
```

### Running Multiple Instances

Start multiple instances of any service on different ports:

```bash
# Start second instance of M1
java -jar service-m1/target/service-m1-1.0.0.jar --server.port=8091

# Start third instance of M1
java -jar service-m1/target/service-m1-1.0.0.jar --server.port=8092
```

All instances register with Eureka, and the Gateway automatically distributes requests across them.

## Configuration Files

### Eureka Server
- Config: `eureka-server/src/main/resources/application.yml`
- Port: 8761
- Registry: Does not register with itself

### API Gateway
- Config: `api-gateway/src/main/resources/application.yml`
- Port: 8080
- Routes: M1, M2, M3 with path-based routing

### Services M1, M2, M3
- Configs: `service-*/src/main/resources/application.yml`
- Ports: 8081, 8082, 8083
- Eureka: All register with Eureka Server
- Databases: H2 in-memory (separate for each)

## Key Features

### Service Discovery
- Automatic service registration
- Dynamic service lookup
- Health monitoring via heartbeats

### API Gateway
- Centralized routing
- Load balancing
- Path-based routing with StripPrefix
- Service discovery integration

### Eureka Dashboard
- Visual service monitoring
- Real-time status updates
- Service metadata viewing

## Best Practices

1. **Always use API Gateway**
   - Route all client traffic through Gateway
   - Never hardcode service URLs

2. **Monitor Eureka Dashboard**
   - Check service registration
   - Verify all services show UP status
   - Monitor for missing services

3. **Check Logs**
   - Monitor startup logs
   - Watch for registration errors
   - Check Gateway routing logs

4. **Service Health**
   - Implement health endpoints
   - Return meaningful status
   - Include dependency checks

5. **Graceful Scaling**
   - Start multiple instances easily
   - Let Eureka handle discovery
   - Gateway automatically load balances

## Troubleshooting

### Service not registering with Eureka
1. Check Eureka Server is running
2. Verify `eureka.client.service-url.defaultZone` in service config
3. Check service logs for connection errors
4. Verify network connectivity

### Gateway cannot route to service
1. Confirm service is registered in Eureka Dashboard
2. Check Gateway logs for routing errors
3. Verify route configuration in Gateway config
4. Test service health endpoint directly

### Service shows DOWN in Eureka
1. Check service logs for errors
2. Verify health endpoint returns 200
3. Check if service is actually running: `ps aux | grep java`
4. Restart service if needed

## Additional Resources

- Full guide: `EUREKA_ACCESS_GUIDE.md`
- Quick start: `QUICK_START.md`
- API documentation: `README.md`
- Run commands: `run-services.sh`
