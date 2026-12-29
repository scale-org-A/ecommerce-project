package com.ecommerce.backend.application.service.impl;

import com.ecommerce.backend.application.dto.response.CartDTO;
import com.ecommerce.backend.application.exception.BadRequestException;
import com.ecommerce.backend.application.exception.ResourceNotFoundException;
import com.ecommerce.backend.application.exception.UnauthorizedException;
import com.ecommerce.backend.application.service.ActivityLogService;
import com.ecommerce.backend.application.service.CartService;
import com.ecommerce.backend.application.service.MapperService;
import com.ecommerce.backend.domain.entity.Cart;
import com.ecommerce.backend.domain.entity.CartItem;
import com.ecommerce.backend.domain.entity.Product;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.infrastructure.repository.CartRepository;
import com.ecommerce.backend.infrastructure.repository.ProductRepository;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final MapperService mapperService;
    private final ActivityLogService activityLogService;

    @Override
    @Transactional
    public CartDTO getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return mapperService.toCartDTO(cart);
    }

    @Override
    @Transactional
    public CartDTO addItem(Long userId, Long productId, Integer quantity) {
        if (quantity <= 0) throw new BadRequestException("Miktar 0'dan büyük olmalı");

        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı: " + productId));

        if (!product.getIsActive() || product.getIsDeleted()) {
            throw new BadRequestException("Bu ürün artık mevcut değil");
        }
        if (product.getStockQuantity() < quantity) {
            throw new BadRequestException("Yetersiz stok");
        }

        // Ürün sepette var mı kontrol et
        CartItem existingItem = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setUnitPrice(product.getUnitPrice());
            cart.getItems().add(newItem);
        }

        Cart savedCart = cartRepository.save(cart);
        activityLogService.log("CART_ITEM_ADDED", savedCart.getUser().getEmail(), "INDIVIDUAL",
                "Ürün sepete eklendi: " + product.getName());
        return mapperService.toCartDTO(savedCart);
    }

    @Override
    @Transactional
    public CartDTO updateItem(Long userId, Long cartItemId, Integer quantity) {
        if (quantity <= 0) throw new BadRequestException("Miktar 0'dan büyük olmalı");

        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Sepet kalemi bulunamadı"));

        if (!item.getCart().getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Bu işlem için yetkiniz yok");
        }

        item.setQuantity(quantity);
        return mapperService.toCartDTO(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartDTO removeItem(Long userId, Long cartItemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Sepet kalemi bulunamadı"));

        if (!item.getCart().getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Bu işlem için yetkiniz yok");
        }

        cart.getItems().remove(item);
        return mapperService.toCartDTO(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cartRepository.deleteAllByCartId(cart.getId());
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserIdWithItems(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });
    }
}