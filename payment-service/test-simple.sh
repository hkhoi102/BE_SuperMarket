#!/bin/bash

echo "=== Testing Payment Service (Simplified) ==="

echo "1. Testing health endpoint..."
curl -X GET http://localhost:8090/api/payments/health

echo -e "\n\n2. Testing create intent..."
curl -X POST http://localhost:8090/api/payments/sepay/intent \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 11,
    "amount": 150000,
    "description": "Test payment",
    "bankCode": "VCB"
  }'

echo -e "\n\n3. Testing webhook (simplified - no Order Service call)..."
curl -X POST http://localhost:8090/api/payments/sepay/webhook \
  -H "Content-Type: application/json" \
  -d @test-webhook-simple.json

echo -e "\n\n4. Testing payment status check..."
curl -X GET http://localhost:8090/api/payments/status/11

echo -e "\n\n=== Test completed! ==="
echo "Note: Frontend should call Order Service directly to update payment status"
