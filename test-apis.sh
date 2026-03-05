#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}======================================"
echo "EPA Agent API Testing Script"
echo "======================================${NC}"
echo ""
echo -e "${GREEN}✓ All tests use API Gateway (http://localhost:8080)${NC}"
echo -e "${GREEN}✓ Services accessed via Eureka service discovery${NC}"
echo ""

# Function to test endpoint
test_endpoint() {
    local name=$1
    local url=$2
    local expected_code=${3:-200}

    echo -e "${YELLOW}Testing: $name${NC}"
    echo "URL: $url"

    response_code=$(curl -s -o /dev/null -w "%{http_code}" "$url")

    if [ "$response_code" -eq "$expected_code" ]; then
        echo -e "${GREEN}✓ Success (HTTP $response_code)${NC}"
    else
        echo -e "${RED}✗ Failed (HTTP $response_code, expected $expected_code)${NC}"
    fi

    # Show response time
    time_total=$(curl -s -o /dev/null -w "%{time_total}" "$url")
    echo "Response time: ${time_total}s"
    echo ""
}

# Function to show response
show_response() {
    local name=$1
    local url=$2

    echo -e "${YELLOW}$name${NC}"
    echo "URL: $url"
    echo -e "${GREEN}Response:${NC}"
    curl -s "$url" | python3 -m json.tool 2>/dev/null || curl -s "$url"
    echo ""
    echo ""
}

# Wait for services to be ready
echo -e "${YELLOW}Checking if services are running...${NC}"
echo ""

services=("http://localhost:8761" "http://localhost:8080" "http://localhost:8081" "http://localhost:8082" "http://localhost:8083")
names=("Eureka" "Gateway" "M1" "M2" "M3")

all_running=true
for i in "${!services[@]}"; do
    if curl -s -o /dev/null -w "%{http_code}" "${services[$i]}" | grep -q "200\|302"; then
        echo -e "${GREEN}✓ ${names[$i]} is running${NC}"
    else
        echo -e "${RED}✗ ${names[$i]} is not running${NC}"
        all_running=false
    fi
done

if [ "$all_running" = false ]; then
    echo ""
    echo -e "${RED}Some services are not running. Please start them first:${NC}"
    echo "./start-all.sh"
    exit 1
fi

echo ""
echo -e "${BLUE}======================================"
echo "Testing Service M1 (Products)"
echo "======================================${NC}"
echo ""

test_endpoint "Health Check" "http://localhost:8080/m1/api/products/health"
test_endpoint "Get All Products" "http://localhost:8080/m1/api/products"
test_endpoint "Get Product by ID" "http://localhost:8080/m1/api/products/1"
test_endpoint "Search Products" "http://localhost:8080/m1/api/products/search?name=laptop"

echo ""
echo -e "${BLUE}======================================"
echo "Testing Service M2 (Orders - Degrading)"
echo "======================================${NC}"
echo ""

test_endpoint "Health Check" "http://localhost:8080/m2/api/orders/health"
echo -e "${YELLOW}Note: Accessing M2 directly for latency monitoring (exception)${NC}"
show_response "Latency Status (IMPORTANT!)" "http://localhost:8082/api/orders/latency-status"

echo -e "${YELLOW}Testing M2 response time (watch this increase over time!)${NC}"
echo "Running 3 requests to measure latency..."
echo ""

for i in {1..3}; do
    echo "Request $i:"
    time curl -s "http://localhost:8080/m2/api/orders" > /dev/null
    echo ""
done

test_endpoint "Get Orders by Status" "http://localhost:8080/m2/api/orders/status/PENDING"

echo ""
echo -e "${BLUE}======================================"
echo "Testing Service M3 (Transactions - Heavy DB)"
echo "======================================${NC}"
echo ""

test_endpoint "Health Check" "http://localhost:8080/m3/api/transactions/health"

echo -e "${YELLOW}Testing light operation:${NC}"
time curl -s "http://localhost:8080/m3/api/transactions/1" > /dev/null
echo ""

echo -e "${YELLOW}Testing heavy operation (multiple DB queries):${NC}"
time curl -s "http://localhost:8080/m3/api/transactions/account/1001/analysis" > /dev/null
echo ""

echo -e "${YELLOW}Testing very heavy operation (DB + external HTTP call):${NC}"
time curl -s "http://localhost:8080/m3/api/transactions/1/with-external-data" > /dev/null
echo ""

echo ""
echo -e "${BLUE}======================================"
echo "Sample Data Views"
echo "======================================${NC}"
echo ""

show_response "Sample Products (M1)" "http://localhost:8080/m1/api/products"
show_response "Sample Orders (M2)" "http://localhost:8080/m2/api/orders"
show_response "Sample Transactions (M3)" "http://localhost:8080/m3/api/transactions"

echo ""
echo -e "${GREEN}======================================"
echo "Testing Complete!"
echo "======================================${NC}"
echo ""
echo "Key observations:"
echo "  • M1 should have consistent fast response times"
echo "  • M2 response times will increase over the first 5 hours"
echo "  • M3 has varying response times based on query complexity"
echo ""
echo "To monitor M2 latency over time:"
echo "  watch -n 60 'curl -s http://localhost:8082/api/orders/latency-status'"
echo ""
echo "To stress test:"
echo "  ab -n 100 -c 10 http://localhost:8080/m2/api/orders"
echo ""
