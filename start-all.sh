#!/bin/bash

echo "======================================"
echo "EPA Agent Microservices Application"
echo "======================================"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

agent_loc=/home/ubuntu/ishika/java-agent

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo -e "${RED}ERROR: Java is not installed${NC}"
    echo "Please install Java 17 or higher"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo -e "${RED}ERROR: Java 17 or higher is required${NC}"
    echo "Current version: $(java -version 2>&1 | head -n 1)"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}ERROR: Maven is not installed${NC}"
    echo "Please install Maven 3.6 or higher"
    exit 1
fi

echo -e "${GREEN}✓ Java and Maven are installed${NC}"
echo ""

# Build all services
echo -e "${YELLOW}Building all services...${NC}"
mvn clean install -DskipTests

if [ $? -ne 0 ]; then
    echo -e "${RED}ERROR: Build failed${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Build completed successfully${NC}"
echo ""

# Create logs directory
mkdir -p logs

# Function to start a service using java -jar
start_service() {
    local service_name=$1
    local jar_file=$2
    local wait_time=$3

    echo -e "${YELLOW}Starting $service_name...${NC}"
    nohup java -javaagent:"$agent_loc/newrelic.jar" -jar "$jar_file" > "logs/$service_name.log" 2>&1 &
    echo $! > "logs/$service_name.pid"

    echo -e "${GREEN}✓ $service_name started (PID: $(cat logs/$service_name.pid))${NC}"

    if [ "$wait_time" -gt 0 ]; then
        echo -e "${YELLOW}Waiting $wait_time seconds for $service_name to initialize...${NC}"
        sleep "$wait_time"
    fi
    echo ""
}

# Start services in order using JAR files
echo -e "${YELLOW}Starting services...${NC}"
echo ""

start_service "Eureka Server" "eureka-server/target/eureka-server-1.0.0.jar" 30
start_service "API Gateway" "api-gateway/target/api-gateway-1.0.0.jar" 20
start_service "Service M1" "service-m1/target/service-m1-1.0.0.jar" 15
start_service "Service M2" "service-m2/target/service-m2-1.0.0.jar" 15
start_service "Service M3" "service-m3/target/service-m3-1.0.0.jar" 15

echo ""
echo -e "${GREEN}======================================"
echo "All services started successfully!"
echo "======================================${NC}"
echo ""
echo "Service URLs:"
echo "  Eureka Dashboard: http://localhost:8761"
echo "  API Gateway:      http://localhost:8080"
echo ""
echo -e "${YELLOW}IMPORTANT: Access M1, M2, M3 through API Gateway (not directly)${NC}"
echo "  ✓ Service M1 via Gateway: http://localhost:8080/m1/**"
echo "  ✓ Service M2 via Gateway: http://localhost:8080/m2/**"
echo "  ✓ Service M3 via Gateway: http://localhost:8080/m3/**"
echo ""
echo "  Direct URLs (for monitoring only):"
echo "    M1: http://localhost:8081"
echo "    M2: http://localhost:8082"
echo "    M3: http://localhost:8083"
echo ""
echo "Log files are in: ./logs/"
echo ""
echo "Test the services through API Gateway:"
echo "  curl http://localhost:8080/m1/api/products/health"
echo "  curl http://localhost:8080/m2/api/orders/health"
echo "  curl http://localhost:8080/m3/api/transactions/health"
echo ""
echo "Check Eureka Dashboard to see registered services:"
echo "  http://localhost:8761"
echo ""
echo "To stop all services, run: ./stop-all.sh"
echo ""

# Wait a bit more and test services
echo -e "${YELLOW}Waiting 20 more seconds for all services to fully register...${NC}"
sleep 20

echo ""
echo -e "${YELLOW}Testing service health...${NC}"

# Test each service
services=("http://localhost:8761" "http://localhost:8080" "http://localhost:8081" "http://localhost:8082" "http://localhost:8083")
names=("Eureka" "Gateway" "M1" "M2" "M3")

for i in "${!services[@]}"; do
    if curl -s -o /dev/null -w "%{http_code}" "${services[$i]}" | grep -q "200\|302"; then
        echo -e "${GREEN}✓ ${names[$i]} is responding${NC}"
    else
        echo -e "${RED}✗ ${names[$i]} is not responding yet${NC}"
        echo "  Check logs: tail -f logs/${names[$i]}*.log"
    fi
done

echo ""
echo -e "${GREEN}Setup complete! Check README.md for API endpoints and usage.${NC}"
