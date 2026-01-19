# API Documentation

Base URL: `http://localhost:8080`

---

## Products

**Create Product**
```
POST /api/products

Body:
{
  "name": "Laptop",
  "description": "Gaming Laptop", 
  "price": 50000.0,
  "stock": 10
}

Response:
{
  "id": "abc123",
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
```

**Get All Products**
```
GET /api/products
```

**Search Products**
```
GET /api/products/search?q=laptop
```
Returns products where name contains the search term (case insensitive)

---

## Cart

**Add to Cart**
```
POST /api/cart/add

Body:
{
  "userId": "user1",
  "productId": "abc123",
  "quantity": 2
}
```
If the product is already in cart, quantity gets added to existing amount.

**View Cart**
```
GET /api/cart/{userId}
```

**Clear Cart**
```
DELETE /api/cart/{userId}/clear
```

---

## Orders

**Create Order**
```
POST /api/orders

Body:
{
  "userId": "user1"
}

Response:
{
  "id": "order123",
  "userId": "user1",
  "totalAmount": 100000.0,
  "status": "CREATED",
  "createdAt": "2026-01-19T18:13:00Z",
  "items": [
    {
      "productId": "abc123",
      "quantity": 2,
      "price": 50000.0
    }
  ]
}
```
This also clears the cart and reduces product stock.

**Get Order**
```
GET /api/orders/{orderId}
```

**Get User's Orders**
```
GET /api/orders/user/{userId}
```
Returns all orders placed by that user.

**Cancel Order**
```
POST /api/orders/{orderId}/cancel
```
Only works if order status is CREATED. Restores product stock.

---

## Payment

**Create Payment**
```
POST /api/payments/create

Body:
{
  "orderId": "order123",
  "amount": 100000.0
}

Response:
{
  "id": "pay123",
  "orderId": "order123", 
  "amount": 100000.0,
  "status": "PENDING",
  "paymentId": "pay_abc123",
  "createdAt": "2026-01-19T18:15:00Z"
}
```

After 3 seconds the mock payment service sends a webhook and order status becomes PAID.

---

## Errors

When something goes wrong you get:
```
{
  "timestamp": "2026-01-19T18:20:00.000+00:00",
  "status": 500,
  "error": "Internal Server Error", 
  "message": "Product not found"
}
```

Common errors:
- Product not found
- Insufficient stock
- Cart is empty
- Order not found
- Only CREATED orders can be cancelled
