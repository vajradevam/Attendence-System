#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Attendance System - Complete Setup${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to print status
print_status() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓${NC} $2"
    else
        echo -e "${RED}✗${NC} $2"
        exit 1
    fi
}

# 1. Check prerequisites
echo -e "${YELLOW}Step 1: Checking prerequisites...${NC}"
echo ""

if command_exists docker; then
    print_status 0 "Docker is installed"
else
    print_status 1 "Docker is not installed. Please install Docker first."
fi

if command_exists node; then
    NODE_VERSION=$(node --version)
    print_status 0 "Node.js is installed ($NODE_VERSION)"
else
    print_status 1 "Node.js is not installed. Please install Node.js first."
fi

if command_exists npm; then
    NPM_VERSION=$(npm --version)
    print_status 0 "npm is installed ($NPM_VERSION)"
else
    print_status 1 "npm is not installed. Please install npm first."
fi

if command_exists mvn; then
    MVN_VERSION=$(mvn --version | head -n 1)
    print_status 0 "Maven is installed ($MVN_VERSION)"
else
    print_status 1 "Maven is not installed. Please install Maven first."
fi

echo ""

# 2. Setup MariaDB
echo -e "${YELLOW}Step 2: Setting up MariaDB...${NC}"
echo ""

# Check if MariaDB container exists
if docker ps -a --format '{{.Names}}' | grep -q '^attendance-mariadb$'; then
    echo -e "${BLUE}MariaDB container already exists${NC}"
    
    # Check if it's running
    if docker ps --format '{{.Names}}' | grep -q '^attendance-mariadb$'; then
        echo -e "${GREEN}✓${NC} MariaDB is already running"
    else
        echo "Starting existing MariaDB container..."
        docker start attendance-mariadb
        print_status $? "MariaDB container started"
    fi
else
    echo "Creating and starting MariaDB container..."
    docker-compose up -d mariadb
    print_status $? "MariaDB container created and started"
fi

# Wait for MariaDB to be ready
echo "Waiting for MariaDB to be ready..."
MAX_TRIES=30
TRIES=0
while ! docker exec attendance-mariadb mysqladmin ping -h localhost -u root -proot_password --silent > /dev/null 2>&1; do
    TRIES=$((TRIES+1))
    if [ $TRIES -ge $MAX_TRIES ]; then
        print_status 1 "MariaDB failed to start"
    fi
    echo -n "."
    sleep 1
done
echo ""
print_status 0 "MariaDB is ready"

echo ""

# 3. Build backend
echo -e "${YELLOW}Step 3: Building backend...${NC}"
echo ""

cd backend
mvn clean package -DskipTests
BUILD_STATUS=$?
cd ..

if [ $BUILD_STATUS -eq 0 ]; then
    print_status 0 "Backend built successfully"
else
    print_status 1 "Backend build failed"
fi

echo ""

# 4. Install frontend dependencies
echo -e "${YELLOW}Step 4: Installing frontend dependencies...${NC}"
echo ""

cd frontend
if [ ! -d "node_modules" ]; then
    npm install
    print_status $? "Frontend dependencies installed"
else
    print_status 0 "Frontend dependencies already installed"
fi
cd ..

echo ""

# 5. Start backend (Spring Boot will auto-create schema and seed data)
echo -e "${YELLOW}Step 5: Starting Spring Boot backend...${NC}"
echo -e "${BLUE}(Database will be automatically created and seeded)${NC}"
echo ""

cd backend
java -jar target/attendance-system.jar > ../backend.log 2>&1 &
BACKEND_PID=$!
cd ..

# Wait for backend to start
echo "Waiting for backend to start..."
MAX_TRIES=60
TRIES=0
while ! curl -s http://localhost:8080/api/auth/login > /dev/null 2>&1; do
    TRIES=$((TRIES+1))
    if [ $TRIES -ge $MAX_TRIES ]; then
        echo -e "${RED}✗${NC} Backend failed to start. Check backend.log for details."
        kill $BACKEND_PID 2>/dev/null
        exit 1
    fi
    echo -n "."
    sleep 1
done
echo ""
print_status 0 "Backend started successfully (PID: $BACKEND_PID)"

echo ""

# 6. Start frontend
echo -e "${YELLOW}Step 6: Starting React frontend...${NC}"
echo ""

cd frontend
npm run dev > ../frontend.log 2>&1 &
FRONTEND_PID=$!
cd ..

# Wait for frontend to start
echo "Waiting for frontend to start..."
sleep 5
print_status 0 "Frontend started successfully (PID: $FRONTEND_PID)"

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  Setup Complete!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo -e "${BLUE}Application URLs:${NC}"
echo -e "  Frontend:  ${GREEN}http://localhost:3000${NC}"
echo -e "  Backend:   ${GREEN}http://localhost:8080${NC}"
echo ""
echo -e "${BLUE}Login Credentials:${NC}"
echo -e "  ${YELLOW}Admin:${NC}"
echo -e "    Username: ${GREEN}admin${NC}"
echo -e "    Password: ${GREEN}admin123${NC}"
echo ""
echo -e "  ${YELLOW}Teacher:${NC}"
echo -e "    Username: ${GREEN}john.doe${NC}"
echo -e "    Password: ${GREEN}teacher123${NC}"
echo ""
echo -e "${BLUE}Process IDs:${NC}"
echo -e "  Backend PID:  ${BACKEND_PID}"
echo -e "  Frontend PID: ${FRONTEND_PID}"
echo ""
echo -e "${BLUE}To stop the application:${NC}"
echo -e "  kill ${BACKEND_PID} ${FRONTEND_PID}"
echo ""
echo -e "${BLUE}Logs:${NC}"
echo -e "  Backend:  ./backend.log"
echo -e "  Frontend: ./frontend.log"
echo ""
echo -e "${YELLOW}Note: Database is automatically recreated on every backend restart${NC}"
echo ""
