#!/bin/bash


GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' 

check_docker() {
    if ! docker info >/dev/null 2>&1; then
        echo -e "${RED}Error: Docker is not running${NC}"
        return 1
    fi
}

print_usage() {
    echo -e "${YELLOW}Usage: $0 [OPTIONS]${NC}"
    echo "Options:"
    echo "  java        - Run the application using Java/Maven"
    echo "  docker      - Run the application using Docker"
    echo "  build       - Build the Docker image"
    echo "  stop        - Stop the running container"
    echo "  test-api    - Test all API endpoints"
    echo "  create-user - Create a new user"
    echo "  get-user    - Get user by ID"
    echo "  update-user - Update user email"
    echo "  delete-user - Delete user by ID"
    echo "  help        - Show this help message"
}


run_with_java() {
    echo -e "${GREEN}Starting application with Maven...${NC}"
    ./mvnw clean spring-boot:run
}


build_docker() {
    echo -e "${GREEN}Building Docker image...${NC}"
    docker build -t user-management-service .
}

run_with_docker() {
    check_docker || return 1
    
    echo -e "${GREEN}Checking for existing containers...${NC}"
    if docker ps -a | grep -q user-management-service; then
        echo -e "${YELLOW}Removing existing container...${NC}"
        docker rm -f user-management-service
    fi
    
    echo -e "${GREEN}Running application in Docker...${NC}"
    docker run -d \
        --name user-management-service \
        -p 8080:8080 \
        user-management-service
    
    echo -e "${GREEN}Container started. You can access the application at http://localhost:8080/users/api/v1${NC}"
    echo -e "${YELLOW}To view logs, run: docker logs -f user-management-service${NC}"
}

stop_docker() {
    check_docker || return 1
    
    if docker ps -a | grep -q user-management-service; then
        echo -e "${GREEN}Stopping and removing container...${NC}"
        docker stop user-management-service
        docker rm user-management-service
    else
        echo -e "${YELLOW}No container found to stop${NC}"
    fi
}



show_curl_output() {
    local METHOD=$1
    local URL=$2
    local RESPONSE=$3
    
    echo -e "${GREEN}Request [$METHOD] $URL${NC}"
    if [ ! -z "$4" ]; then
        echo -e "Request body:"
        echo "$4" | format_json
    fi
    echo -e "\nResponse:"
    echo "$RESPONSE" | head -n 1 | format_json
    HTTP_STATUS=$(echo "$RESPONSE" | tail -n 1)
    echo -e "Status code: $HTTP_STATUS"
}

test_all_apis() {
    local BASE_URL="http://localhost:8080/users/api/v1"
    echo -e "${GREEN}Testing all API endpoints...${NC}"
    
    echo -e "\n${YELLOW}1. Creating a new user${NC}"
    local CREATE_BODY='{"name":"John Doe","email":"john@example.com"}'
    CREATE_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $BASE_URL \
        -H "Content-Type: application/json" \
        -d "$CREATE_BODY")
    show_curl_output "POST" "$BASE_URL" "$CREATE_RESPONSE" "$CREATE_BODY"
    
    if command -v jq &> /dev/null; then
        USER_ID=$(echo "$CREATE_RESPONSE" | head -n 1 | jq -r '.id')
    else
        USER_ID=$(echo "$CREATE_RESPONSE" | head -n 1 | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
    fi
    
    # Get user
    echo -e "\n${YELLOW}2. Getting user details${NC}"
    GET_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/$USER_ID")
    show_curl_output "GET" "$BASE_URL/$USER_ID" "$GET_RESPONSE"
    
    # Update user
    echo -e "\n${YELLOW}3. Updating user email${NC}"
    local UPDATE_BODY='{"name":"John Doe","email":"john.updated@example.com"}'
    UPDATE_RESPONSE=$(curl -s -w "\n%{http_code}" -X PUT "$BASE_URL/$USER_ID/email" \
        -H "Content-Type: application/json" \
        -d "$UPDATE_BODY")
    show_curl_output "PUT" "$BASE_URL/$USER_ID/email" "$UPDATE_RESPONSE" "$UPDATE_BODY"
    
    # Get updated user
    echo -e "\n${YELLOW}4. Getting updated user details${NC}"
    GET_UPDATED_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/$USER_ID")
    show_curl_output "GET" "$BASE_URL/$USER_ID" "$GET_UPDATED_RESPONSE"
    
    # Delete user
    echo -e "\n${YELLOW}5. Deleting user${NC}"
    DELETE_RESPONSE=$(curl -s -w "\n%{http_code}" -X DELETE "$BASE_URL/$USER_ID")
    show_curl_output "DELETE" "$BASE_URL/$USER_ID" "$DELETE_RESPONSE"
}


create_user() {
    echo -e "${YELLOW}Enter user details:${NC}"
    read -p "Name: " name
    read -p "Email: " email
    
    local BASE_URL="http://localhost:8080/users/api/v1"
    local BODY="{\"name\":\"$name\",\"email\":\"$email\"}"
    local RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL" \
        -H "Content-Type: application/json" \
        -d "$BODY")
    show_curl_output "POST" "$BASE_URL" "$RESPONSE" "$BODY"
}


get_user() {
    read -p "Enter user ID: " id
    local BASE_URL="http://localhost:8080/users/api/v1/$id"
    local RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL")
    show_curl_output "GET" "$BASE_URL" "$RESPONSE"
}


update_user() {
    read -p "Enter user ID: " id
    read -p "Enter new email: " email
    read -p "Enter name: " name
    
    local BASE_URL="http://localhost:8080/users/api/v1/$id/email"
    local BODY="{\"name\":\"$name\",\"email\":\"$email\"}"
    local RESPONSE=$(curl -s -w "\n%{http_code}" -X PUT "$BASE_URL" \
        -H "Content-Type: application/json" \
        -d "$BODY")
    show_curl_output "PUT" "$BASE_URL" "$RESPONSE" "$BODY"
}


delete_user() {
    read -p "Enter user ID to delete: " id
    local BASE_URL="http://localhost:8080/users/api/v1/$id"
    local RESPONSE=$(curl -s -w "\n%{http_code}" -X DELETE "$BASE_URL")
    show_curl_output "DELETE" "$BASE_URL" "$RESPONSE"
}


format_json() {
    if command -v jq &> /dev/null; then
        jq '.'
    else
        cat
    fi
}

case "$1" in
    "java")
        run_with_java
        ;;
    "docker")
        run_with_docker
        ;;
    "build")
        build_docker
        ;;
    "stop")
        stop_docker
        ;;
    "test-api")
        test_all_apis
        ;;
    "create-user")
        create_user
        ;;
    "get-user")
        get_user
        ;;
    "update-user")
        update_user
        ;;
    "delete-user")
        delete_user
        ;;
    "help")
        print_usage
        ;;
    *)
        echo -e "${RED}Invalid option${NC}"
        print_usage
        exit 1
        ;;
esac