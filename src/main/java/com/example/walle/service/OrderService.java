package com.example.walle.service;

import com.example.walle.model.CartItem;
import com.example.walle.model.Order;
import com.example.walle.model.OrderItem;
import com.example.walle.model.Product;
import com.example.walle.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;

    @Transactional
    public Order createOrder(String userId) {
        List<CartItem> cartItems = cartService.getCart(userId);
        
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        List<OrderItem> orderItems = cartItems.stream().map(cartItem -> {
            Product product = productService.getProductById(cartItem.getProductId());
            
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for " + product.getName());
            }

            product.setStock(product.getStock() - cartItem.getQuantity());
            productService.createProduct(product);

            OrderItem item = new OrderItem();
            item.setProductId(cartItem.getProductId());
            item.setQuantity(cartItem.getQuantity());
            item.setPrice(product.getPrice());
            return item;
        }).collect(Collectors.toList());

        double total = orderItems.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();

        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        
        cartService.clearCart(userId);
        
        return savedOrder;
    }

    public Order getOrder(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public void updateOrderStatus(String orderId, String status) {
        Order order = getOrder(orderId);
        order.setStatus(status);
        orderRepository.save(order);
    }

    public List<Order> getOrdersByUserId(String userId) {
        return orderRepository.findByUserId(userId);
    }

    @Transactional
    public Order cancelOrder(String orderId) {
        Order order = getOrder(orderId);
        
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Only CREATED orders can be cancelled");
        }

        for (OrderItem item : order.getItems()) {
            Product product = productService.getProductById(item.getProductId());
            product.setStock(product.getStock() + item.getQuantity());
            productService.createProduct(product);
        }

        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }
}
