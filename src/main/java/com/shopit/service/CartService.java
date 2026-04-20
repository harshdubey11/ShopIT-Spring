package com.shopit.service;

import com.shopit.model.Cart;
import com.shopit.model.Product;
import com.shopit.repository.CartRepository;
import com.shopit.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public List<Cart> getCartByUser(String userId) {
        List<Cart> items = cartRepository.findByUserId(userId);
        items.forEach(this::populateProduct);
        return items;
    }

    public Cart addToCart(String userId, String productId, int quantity) {
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        Cart saved = cartRepository.save(cart);
        populateProduct(saved);
        return saved;
    }

    public Cart updateCart(String cartId, Map<String, Object> updates) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        if (updates.containsKey("quantity")) {
            cart.setQuantity(((Number) updates.get("quantity")).intValue());
        }
        if (updates.containsKey("productId")) {
            cart.setProductId((String) updates.get("productId"));
        }
        Cart saved = cartRepository.save(cart);
        populateProduct(saved);
        return saved;
    }

    public Cart deleteFromCart(String cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        cartRepository.deleteById(cartId);
        return cart;
    }

    // Mimics Mongoose .populate('product')
    private void populateProduct(Cart cart) {
        if (cart.getProductId() != null) {
            productRepository.findById(cart.getProductId())
                    .ifPresent(cart::setProduct);
        }
    }
}
