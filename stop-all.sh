#!/bin/bash

echo "======================================"
echo "Stopping EPA Agent Microservices"
echo "======================================"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to stop a service by PID file
stop_service() {
    local service_name=$1
    local pid_file="logs/$service_name.pid"

    if [ -f "$pid_file" ]; then
        local pid=$(cat "$pid_file")
        if ps -p "$pid" > /dev/null 2>&1; then
            echo -e "${YELLOW}Stopping $service_name (PID: $pid)...${NC}"
            kill "$pid"
            sleep 2

            # Force kill if still running
            if ps -p "$pid" > /dev/null 2>&1; then
                echo -e "${YELLOW}Force stopping $service_name...${NC}"
                kill -9 "$pid"
            fi

            echo -e "${GREEN}✓ $service_name stopped${NC}"
        else
            echo -e "${YELLOW}$service_name is not running (PID $pid not found)${NC}"
        fi
        rm -f "$pid_file"
    else
        echo -e "${YELLOW}No PID file found for $service_name${NC}"
    fi
}

# Stop services in reverse order
stop_service "Service M3"
stop_service "Service M2"
stop_service "Service M1"
stop_service "API Gateway"
stop_service "Eureka Server"

echo ""
echo -e "${YELLOW}Checking for any remaining Java processes on service ports...${NC}"

# Kill by port as backup
ports=(8761 8080 8081 8082 8083)
port_names=("Eureka" "Gateway" "M1" "M2" "M3")

for i in "${!ports[@]}"; do
    port=${ports[$i]}
    name=${port_names[$i]}

    if command -v lsof &> /dev/null; then
        pid=$(lsof -ti:$port 2>/dev/null)
        if [ ! -z "$pid" ]; then
            echo -e "${YELLOW}Found process on port $port ($name), killing PID $pid...${NC}"
            kill -9 "$pid" 2>/dev/null
            echo -e "${GREEN}✓ Killed process on port $port${NC}"
        fi
    fi
done

echo ""
echo -e "${GREEN}======================================"
echo "All services stopped"
echo "======================================${NC}"
echo ""

# Clean up log files if desired
read -p "Do you want to delete log files? (y/N) " -n 1 -r
echo ""
if [[ $REPLY =~ ^[Yy]$ ]]; then
    rm -rf logs/*.log
    echo -e "${GREEN}✓ Log files deleted${NC}"
else
    echo -e "${YELLOW}Log files kept in ./logs/${NC}"
fi

echo ""
echo "Services stopped. To restart, run: ./start-all.sh"
