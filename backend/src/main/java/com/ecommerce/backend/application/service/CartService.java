package com.ecommerce.backend.application.service;

import com.ecommerce.backend.application.dto.response.CartDTO;

public interface CartService {
    CartDTO getCart(Long userId);
    CartDTO addItem(Long userId, Long productId, Integer quantity);
    CartDTO updateItem(Long userId, Long cartItemId, Integer quantity);
    CartDTO removeItem(Long userId, Long cartItemId);
    void clearCart(Long userId);
}