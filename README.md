curl --location 'http://localhost:8085/payments' \
--header 'Idempotency-Key: abc-123' \
--header 'Content-Type: application/json' \
--data '{
  "orderId": "ORD-1",
  "amount": 500,
  "currency": "INR"
}'
