# Quick Start Guide

## 1. Build and Start (5 minutes)

```bash
# Build all services
mvn clean install

# Start all services
./start-all.sh

# Wait 2-3 minutes for all services to start and register
```

## 2. Verify Services Are Running

```bash
# Check Eureka Dashboard
open http://localhost:8761

# Test all services
./test-apis.sh
```

## 3. Test M2 Latency Degradation

```bash
# Check current latency status
curl http://localhost:8082/api/orders/latency-status

# Test response time (run multiple times over hours)
time curl http://localhost:8080/m2/api/orders

# Compare with stable M1
time curl http://localhost:8080/m1/api/products
```

## Key Endpoints

### M1 - Products (Fast, Stable)
```bash
curl http://localhost:8080/m1/api/products
curl http://localhost:8080/m1/api/products/1
curl "http://localhost:8080/m1/api/products/search?name=laptop"
```

### M2 - Orders (Degrading over 5 hours)
```bash
curl http://localhost:8080/m2/api/orders
curl http://localhost:8082/api/orders/latency-status  # Check degradation!
curl http://localhost:8080/m2/api/orders/status/PENDING
```

### M3 - Transactions (Heavy DB + External Calls)
```bash
# Light query
curl http://localhost:8080/m3/api/transactions

# Heavy query (multiple DB operations)
curl http://localhost:8080/m3/api/transactions/account/1001/analytics

# Very heavy (DB + external HTTP call)
curl http://localhost:8080/m3/api/transactions/1/with-external-data
```

## H2 Database Access

- **M1**: http://localhost:8081/h2-console (JDBC: `jdbc:h2:mem:m1db`, user: `sa`)
- **M2**: http://localhost:8082/h2-console (JDBC: `jdbc:h2:mem:m2db`, user: `sa`)
- **M3**: http://localhost:8083/h2-console (JDBC: `jdbc:h2:mem:m3db`, user: `sa`)

## Stop Services

```bash
./stop-all.sh
```

## M2 Latency Behavior

| Time     | Status      | Latency     |
|----------|-------------|-------------|
| 0-5h     | DEGRADING   | Increasing  |
| 5-10h    | RECOVERED   | Normal      |
| 10h+     | (repeats)   | Cycle again |

Monitor with:
```bash
watch -n 60 'curl -s http://localhost:8082/api/orders/latency-status'
```

## Load Testing

```bash
# Install Apache Bench
brew install httpd  # macOS

# Test M2 under load
ab -n 100 -c 10 http://localhost:8080/m2/api/orders

# Compare with M1
ab -n 100 -c 10 http://localhost:8080/m1/api/products
```

## Troubleshooting

**Services not starting?**
- Check Java 17+: `java -version`
- Check Maven 3.6+: `mvn -version`
- Check ports are free: 8080, 8081, 8082, 8083, 8761

**Services not in Eureka?**
- Wait 60 seconds
- Check logs: `tail -f logs/*.log`

**M2 latency not visible?**
- Wait a few minutes - degradation is gradual
- Run concurrent requests: `for i in {1..10}; do curl http://localhost:8080/m2/api/orders & done`
- Check status: `curl http://localhost:8082/api/orders/latency-status`

## Architecture

```
Gateway (8080)
    ├── M1 (8081) - Products     [Normal latency]
    ├── M2 (8082) - Orders       [Degrading latency - CPU-based]
    └── M3 (8083) - Transactions [Heavy DB + external calls]

All registered with Eureka (8761)
```

## What Makes This Special

✓ **No Thread.sleep()**: M2 uses real CPU work (prime calculations, math ops)
✓ **Realistic patterns**: M2 degrades over 5 hours like real memory leaks
✓ **Auto-recovery**: M2 recovers after 5 hours simulating restart/cleanup
✓ **Real DB latency**: M3 uses complex queries, not artificial delays
✓ **External calls**: M3 makes real HTTP calls to external APIs
✓ **Production-ready**: Full microservices with Eureka, Gateway, H2

See **README.md** for complete documentation.
