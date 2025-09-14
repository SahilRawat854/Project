#!/bin/bash

# Bike Rental API Demo Script
# This script demonstrates the complete booking flow

BASE_URL="http://localhost:8080"
API_BASE="$BASE_URL/api"

echo "=== Bike Rental API Demo Script ==="
echo "Base URL: $BASE_URL"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to make API calls and display results
make_api_call() {
    local method=$1
    local endpoint=$2
    local data=$3
    local description=$4
    local auth_header=$5
    
    echo -e "${BLUE}--- $description ---${NC}"
    echo "Endpoint: $method $endpoint"
    
    if [ -n "$data" ]; then
        echo "Request Data: $data"
    fi
    
    local curl_cmd="curl -s -X $method"
    
    if [ -n "$auth_header" ]; then
        curl_cmd="$curl_cmd -H 'Authorization: Bearer $auth_header'"
    fi
    
    curl_cmd="$curl_cmd -H 'Content-Type: application/json'"
    
    if [ -n "$data" ]; then
        curl_cmd="$curl_cmd -d '$data'"
    fi
    
    curl_cmd="$curl_cmd '$endpoint'"
    
    echo "Executing: $curl_cmd"
    echo ""
    
    response=$(eval $curl_cmd)
    echo -e "${GREEN}Response:${NC}"
    echo "$response" | jq . 2>/dev/null || echo "$response"
    echo ""
    echo "----------------------------------------"
    echo ""
    
    # Extract token or ID from response if needed
    if [[ $endpoint == *"/login"* ]]; then
        AUTH_TOKEN=$(echo "$response" | jq -r '.token // empty' 2>/dev/null)
        USER_ID=$(echo "$response" | jq -r '.userId // empty' 2>/dev/null)
    elif [[ $endpoint == *"/bookings"* && $method == "POST" ]]; then
        BOOKING_ID=$(echo "$response" | jq -r '.bookingId // empty' 2>/dev/null)
    fi
}

echo -e "${YELLOW}1. ADMIN LOGIN${NC}"
make_api_call "POST" "$API_BASE/auth/login" '{
    "email": "admin@bikerental.com",
    "password": "admin123"
}' "Admin Login"

ADMIN_TOKEN=$AUTH_TOKEN
echo -e "${GREEN}Admin Token: $ADMIN_TOKEN${NC}"
echo ""

echo -e "${YELLOW}2. USER REGISTRATION${NC}"
make_api_call "POST" "$API_BASE/auth/register" '{
    "email": "demo.user@example.com",
    "phone": "+1234567890",
    "password": "DemoUser123!",
    "fullName": "Demo User",
    "dateOfBirth": "1990-05-15",
    "address": "123 Demo Street, Demo City, DC 12345"
}' "Register New User"

echo -e "${YELLOW}3. USER LOGIN${NC}"
make_api_call "POST" "$API_BASE/auth/login" '{
    "email": "demo.user@example.com",
    "password": "DemoUser123!"
}' "User Login"

USER_TOKEN=$AUTH_TOKEN
USER_ID_DEMO=$USER_ID
echo -e "${GREEN}User Token: $USER_TOKEN${NC}"
echo -e "${GREEN}User ID: $USER_ID_DEMO${NC}"
echo ""

echo -e "${YELLOW}4. ADMIN VERIFIES USER${NC}"
make_api_call "POST" "$API_BASE/admin/users/$USER_ID_DEMO/verify" '{
    "approved": true,
    "reason": "Demo user verification - documents approved"
}' "Admin Verifies User" "$ADMIN_TOKEN"

echo -e "${YELLOW}5. GET AVAILABLE BIKES${NC}"
make_api_call "GET" "$API_BASE/bikes?available=true&page=0&size=10" "" "Get Available Bikes" "$USER_TOKEN"

echo -e "${YELLOW}6. GET BIKE DETAILS (Using Bike ID 1)${NC}"
make_api_call "GET" "$API_BASE/bikes/1" "" "Get Bike Details" "$USER_TOKEN"

echo -e "${YELLOW}7. GET PRICING ESTIMATE${NC}"
make_api_call "POST" "$API_BASE/bookings/estimate" '{
    "bikeId": 1,
    "type": "HOURLY",
    "startTime": "2024-03-15T10:00:00",
    "endTime": "2024-03-15T18:00:00",
    "helmetIncluded": true,
    "navigationDeviceIncluded": true,
    "insuranceIncluded": true
}' "Get Pricing Estimate" "$USER_TOKEN"

echo -e "${YELLOW}8. CREATE BOOKING${NC}"
make_api_call "POST" "$API_BASE/bookings" '{
    "bikeId": 1,
    "startTime": "2024-03-15T10:00:00",
    "endTime": "2024-03-15T18:00:00",
    "type": "HOURLY",
    "helmetIncluded": true,
    "navigationDeviceIncluded": true,
    "insuranceIncluded": true,
    "pickupLocation": "Main Office - 123 Main St"
}' "Create Booking" "$USER_TOKEN"

echo -e "${GREEN}Booking ID: $BOOKING_ID${NC}"
echo ""

echo -e "${YELLOW}9. CREATE PAYMENT INTENT${NC}"
make_api_call "POST" "$API_BASE/payments/create-intent" '{
    "bookingId": '$BOOKING_ID'
}' "Create Payment Intent" "$USER_TOKEN"

echo -e "${YELLOW}10. GET USER BOOKINGS${NC}"
make_api_call "GET" "$API_BASE/bookings?page=0&size=10" "" "Get User Bookings" "$USER_TOKEN"

echo -e "${YELLOW}11. START TRACKING (Admin/Fleet)${NC}"
make_api_call "POST" "$API_BASE/telemetry/booking/$BOOKING_ID/start-tracking" "" "Start Real-time Tracking" "$ADMIN_TOKEN"

echo -e "${YELLOW}12. SUBMIT TELEMETRY DATA${NC}"
make_api_call "POST" "$API_BASE/telemetry/submit" '{
    "bookingId": '$BOOKING_ID',
    "latitude": 40.7128,
    "longitude": -74.0060,
    "speed": 25.5,
    "heading": 90,
    "altitude": 10.5,
    "accuracy": 5.0,
    "deviceId": "demo-device-001"
}' "Submit Telemetry Data" "$USER_TOKEN"

echo -e "${YELLOW}13. GET BOOKING STATISTICS${NC}"
make_api_call "GET" "$API_BASE/telemetry/booking/$BOOKING_ID/statistics" "" "Get Booking Statistics" "$USER_TOKEN"

echo -e "${YELLOW}14. EXTEND BOOKING${NC}"
make_api_call "POST" "$API_BASE/bookings/$BOOKING_ID/extend" '{
    "newEndTime": "2024-03-15T20:00:00"
}' "Extend Booking" "$USER_TOKEN"

echo -e "${YELLOW}15. ADMIN DASHBOARD ANALYTICS${NC}"
make_api_call "GET" "$API_BASE/admin/dashboard" "" "Get Admin Dashboard Analytics" "$ADMIN_TOKEN"

echo -e "${YELLOW}16. GET REVENUE ANALYTICS${NC}"
make_api_call "GET" "$API_BASE/admin/analytics/revenue?days=30" "" "Get Revenue Analytics" "$ADMIN_TOKEN"

echo -e "${YELLOW}17. GET SYSTEM HEALTH${NC}"
make_api_call "GET" "$API_BASE/admin/system/health" "" "Get System Health" "$ADMIN_TOKEN"

echo -e "${GREEN}=== DEMO COMPLETED SUCCESSFULLY ===${NC}"
echo ""
echo -e "${BLUE}Summary:${NC}"
echo "- Registered and verified a demo user"
echo "- Listed available bikes and got pricing estimates"
echo "- Created a booking and payment intent"
echo "- Demonstrated real-time tracking with telemetry"
echo "- Showed booking extension capabilities"
echo "- Displayed admin analytics and system health"
echo ""
echo -e "${YELLOW}Next Steps:${NC}"
echo "- Complete the payment flow using Stripe test cards"
echo "- Test WebSocket connections for real-time updates"
echo "- Explore dispute and reward features"
echo "- Try fleet management operations"
echo ""
echo -e "${BLUE}WebSocket Endpoint:${NC} ws://localhost:8080/ws"
echo -e "${BLUE}Admin Dashboard:${NC} http://localhost:8080/admin"
echo -e "${BLUE}API Documentation:${NC} http://localhost:8080/swagger-ui.html"
