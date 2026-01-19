# Wall-E - E-Commerce Backend API

A simple e-commerce backend built with Spring Boot and MongoDB for the in-class assignment.

## Demo Video
https://drive.google.com/file/d/1NlxPwdWu8CsdTtmuK61uejOC5LMhsDLj/view?usp=sharing

## Tech Used
- Spring Boot 4.0.1
- MongoDB
- Java 21
- Maven

## How to Run

First make sure MongoDB is running. I used Docker:
```
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

Then run the server:
```
mvn clean spring-boot:run
```

Server starts at http://localhost:8080

## Project Structure

```
src/main/java/com/example/walle/
├── model/          - entities (User, Product, Cart, Order, Payment)
├── repository/     - MongoDB repos
├── service/        - business logic
├── controller/     - REST endpoints
├── dto/            - request objects
└── webhook/        - payment callback handler
```

## API Endpoints

### Products
- `POST /api/products` - create new product
- `GET /api/products` - get all products
- `GET /api/products/search?q=name` - search by name

### Cart
- `POST /api/cart/add` - add item to cart
- `GET /api/cart/{userId}` - view user's cart
- `DELETE /api/cart/{userId}/clear` - empty the cart

### Orders
- `POST /api/orders` - create order from cart
- `GET /api/orders/{orderId}` - get order details
- `GET /api/orders/user/{userId}` - get all orders for user
- `POST /api/orders/{orderId}/cancel` - cancel order (only if not paid)

### Payment
- `POST /api/payments/create` - start payment

The mock payment service waits 3 seconds then sends a webhook to update the order status from CREATED to PAID.

## Testing

Import `Wall-E.postman_collection.json` into Postman.

Basic flow:
1. Create a product
2. Add it to cart
3. Create order (this clears the cart and reserves stock)
4. Create payment
5. Wait 3 seconds
6. Check order - status should be PAID

## Database

Using MongoDB with these collections:
- products
- cart_items  
- orders
- payments

See `docs/ER_DIAGRAM.md` for the full entity relationship diagram.

## Notes

- OrderItems are embedded inside Order documents (not a separate collection)
- Stock decreases when order is created
- Stock restores if order is cancelled
- Payment webhook is simulated with a 3 second delay using @Async