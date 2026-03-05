# Eureka Service Discovery Access Guide

## Architecture Overview

```
┌──────────┐     ┌─────────────┐     ┌────────────┐
│  Client  │────▶│ API Gateway │────▶│   Eureka   │
└──────────┘     │ (Port 8080) │     │   Server   │
                 └─────────────┘     │ (Port 8761)│
                        │            └────────────┘
                        │                   │
                        │            ┌──────┴──────┐
                        ├───────────▶│ Service M1  │
                        │            │ (Port 8081) │
                        │            └─────────────┘
                        │            ┌─────────────┐
                        ├───────────▶│ Service M2  │
                        │            │ (Port 8082) │
                        │            └─────────────┘
                        │            ┌─────────────┐
                        └───────────▶│ Service M3  │
                                     │ (Port 8083) │
                                     └─────────────┘
```

## ⚠️ Important: Service Access Rules

### ✅ CORRECT: Access services through API Gateway
All client applications should access M1, M2, and M3 through the API Gateway, which uses Eureka for service discovery and load balancing.

**Why?**
- **Service Discovery**: Gateway automatically finds services registered in Eureka
- **Load Balancing**: Distributes traffic across multiple instances
- **Centralized Routing**: Single entry point for all services
- **Resilience**: If a service moves to a different port/host, Gateway updates automatically

### ❌ INCORRECT: Direct service access
Do NOT access services directly at ports 8081, 8082, 8083 in production or client applications.

**Why avoid direct access?**
- Bypasses load balancing
- Hardcodes service locations
- No service discovery benefits
- Breaks microservices architecture principles

## Service Access Through API Gateway

### Gateway Routes Configuration

The API Gateway is configured with the following routes:

| Service | Gateway Route | Direct URL (monitoring only) | Registered Name |
|---------|---------------|------------------------------|-----------------|
| M1 | http://localhost:8080/m1/** | http://localhost:8081 | service-m1 |
| M2 | http://localhost:8080/m2/** | http://localhost:8082 | service-m2 |
| M3 | http://localhost:8080/m3/** | http://localhost:8083 | service-m3 |

### Example API Calls Through Gateway

#### Service M1 (Products)
```bash
# Health check
curl http://localhost:8080/m1/api/products/health

# Get all products
curl http://localhost:8080/m1/api/products

# Get product by ID
curl http://localhost:8080/m1/api/products/1

# Create product
curl -X POST http://localhost:8080/m1/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"New Product","price":99.99,"category":"Electronics"}'
```

#### Service M2 (Orders)
```bash
# Health check
curl http://localhost:8080/m2/api/orders/health

# Get all orders
curl http://localhost:8080/m2/api/orders

# Get order by ID
curl http://localhost:8080/m2/api/orders/1

# Check latency status
curl http://localhost:8080/m2/api/orders/latency-status
```

#### Service M3 (Transactions)
```bash
# Health check
curl http://localhost:8080/m3/api/transactions/health

# Get all transactions
curl http://localhost:8080/m3/api/transactions

# Get transaction by ID
curl http://localhost:8080/m3/api/transactions/1

# Process transaction (calls M1 and M2)
curl -X POST http://localhost:8080/m3/api/transactions/process \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2}'
```

## Eureka Dashboard

### Access the Dashboard
```
http://localhost:8761
```

### What You'll See

1. **System Status**: Eureka server health and configuration
2. **DS Replicas**: Replication nodes (if configured)
3. **Instances currently registered with Eureka**:
   - API-GATEWAY (port 8080)
   - SERVICE-M1 (port 8081)
   - SERVICE-M2 (port 8082)
   - SERVICE-M3 (port 8083)

### Service Registration Information

For each service, Eureka shows:
- **Application**: Service name
- **Status**: UP (running) or DOWN
- **Availability Zones**: Default zone
- **IP Address**: Service host
- **Port**: Service port
- **Homepage URL**: Service root endpoint
- **Health Check URL**: Service health endpoint

## Running Services with java -jar

All services are now started using `java -jar` command:

```bash
# Start Eureka Server
java -jar eureka-server/target/eureka-server-1.0.0.jar

# Start API Gateway (waits for Eureka to be ready)
java -jar api-gateway/target/api-gateway-1.0.0.jar

# Start Service M1
java -jar service-m1/target/service-m1-1.0.0.jar

# Start Service M2
java -jar service-m2/target/service-m2-1.0.0.jar

# Start Service M3
java -jar service-m3/target/service-m3-1.0.0.jar
```

Or use the convenience script:
```bash
./start-all.sh
```

## Service Discovery Flow

1. **Service Registration**
   - M1, M2, M3 start and register with Eureka Server
   - Each service sends heartbeats every 30 seconds

2. **Gateway Discovery**
   - API Gateway fetches service registry from Eureka
   - Gateway knows the locations of all registered services

3. **Client Request**
   - Client sends request to Gateway: `http://localhost:8080/m1/api/products`
   - Gateway looks up `service-m1` in Eureka registry
   - Gateway forwards request to M1 using load balancer (`lb://service-m1`)
   - Response is returned to client

## Load Balancing

The API Gateway uses Spring Cloud LoadBalancer with Eureka:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: service-m1
          uri: lb://service-m1  # lb:// enables load balancing
          predicates:
            - Path=/m1/**
```

If you run multiple instances of M1, requests will be distributed across them automatically.

## Monitoring Service Health

### Through Eureka Dashboard
Visit http://localhost:8761 to see all registered services and their status.

### Through API Gateway
```bash
# Check if Gateway can reach each service
curl http://localhost:8080/m1/api/products/health
curl http://localhost:8080/m2/api/orders/health
curl http://localhost:8080/m3/api/transactions/health
```

### Direct Service Endpoints (Monitoring Only)
Use these only for debugging or monitoring, NOT for client applications:
```bash
curl http://localhost:8081/api/products/health
curl http://localhost:8082/api/orders/health
curl http://localhost:8083/api/transactions/health
```

## Troubleshooting

### Service not showing in Eureka Dashboard

1. Check if service is running: `ps aux | grep java`
2. Check service logs: `tail -f logs/Service-M1.log`
3. Verify Eureka client configuration in `application.yml`
4. Check network connectivity: `curl http://localhost:8761/eureka/apps`

### Gateway cannot reach service

1. Verify service is registered in Eureka Dashboard
2. Check Gateway logs: `tail -f logs/API-Gateway.log`
3. Verify route configuration in Gateway's `application.yml`
4. Test direct service access (temporarily): `curl http://localhost:8081/api/products/health`

### Service registered but requests fail

1. Check service logs for errors
2. Verify service health endpoint is responding
3. Check firewall/security settings
4. Verify service ports are not blocked

## Best Practices

1. **Always use API Gateway for client requests**
   - Clients should only know about the Gateway URL
   - Service ports should not be exposed to clients

2. **Use Eureka Dashboard for monitoring**
   - Check service registration status
   - Verify all instances are UP
   - Monitor service availability

3. **Use direct URLs only for debugging**
   - Direct access should be temporary
   - Don't hardcode service URLs in client applications

4. **Scale services independently**
   - Start multiple instances of any service
   - Gateway automatically load balances requests
   - No client code changes needed

5. **Monitor service health**
   - Check Eureka Dashboard regularly
   - Set up alerts for service DOWN status
   - Monitor Gateway logs for routing issues

## Additional Resources

- Eureka Server: http://localhost:8761
- API Gateway: http://localhost:8080
- Service Logs: `./logs/`
- Stop all services: `./stop-all.sh`
- Test all APIs: `./test-apis.sh`
