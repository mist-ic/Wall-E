package com.example.walle.service;

import com.example.walle.dto.AddToCartRequest;
import com.example.walle.model.CartItem;
import com.example.walle.model.Product;
import com.example.walle.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final ProductService productService;

    public CartItem addToCart(AddToCartRequest request) {
        Product product = productService.getProductById(request.getProductId());
        
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        var existingItem = cartRepository.findByUserIdAndProductId(
                request.getUserId(), request.getProductId());

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            return cartRepository.save(item);
        }

        CartItem newItem = new CartItem();
        newItem.setUserId(request.getUserId());
        newItem.setProductId(request.getProductId());
        newItem.setQuantity(request.getQuantity());
        return cartRepository.save(newItem);
    }

    public List<CartItem> getCart(String userId) {
        return cartRepository.findByUserId(userId);
    }

    @Transactional
    public void clearCart(String userId) {
        cartRepository.deleteByUserId(userId);
    }
}
