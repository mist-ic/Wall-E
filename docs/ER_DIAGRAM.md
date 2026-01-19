# ER Diagram

## Entity Relationships

```
USER (1) -----> (N) CART_ITEM
USER (1) -----> (N) ORDER

PRODUCT (1) -----> (N) CART_ITEM  
PRODUCT (1) -----> (N) ORDER_ITEM

ORDER (1) -----> (1) PAYMENT
ORDER (1) -----> (N) ORDER_ITEM (embedded)
```

## Entities

### User
| Field | Type |
|-------|------|
| id | String (PK) |
| username | String |
| email | String |

### Product
| Field | Type |
|-------|------|
| id | String (PK) |
| name | String |
| description | String |
| price | Double |
| stock | Integer |

### CartItem
| Field | Type |
|-------|------|
| id | String (PK) |
| userId | String (FK) |
| productId | String (FK) |
| quantity | Integer |

### Order
| Field | Type |
|-------|------|
| id | String (PK) |
| userId | String (FK) |
| totalAmount | Double |
| status | String |
| createdAt | Instant |
| items | List of OrderItem |

### OrderItem (embedded in Order)
| Field | Type |
|-------|------|
| productId | String |
| quantity | Integer |
| price | Double |

### Payment
| Field | Type |
|-------|------|
| id | String (PK) |
| orderId | String (FK) |
| amount | Double |
| status | String |
| paymentId | String |
| createdAt | Instant |

## Status Values

Order: CREATED, PAID, FAILED, CANCELLED

Payment: PENDING, SUCCESS, FAILED
