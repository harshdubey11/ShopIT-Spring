package com.shopit.controller;

import com.shopit.dto.CartRequest;
import com.shopit.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // GET /cart
    @GetMapping
    public ResponseEntity<?> getCart() {
        try {
            String userId = getCurrentUserId();
            return ResponseEntity.ok(cartService.getCartByUser(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // POST /cart
    @PostMapping
    public ResponseEntity<?> addToCart(@RequestBody CartRequest request) {
        try {
            String userId = getCurrentUserId();
            return ResponseEntity.status(201)
                    .body(cartService.addToCart(userId, request.getProductId(), request.getQuantity()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // PATCH /cart/:id
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateCart(@PathVariable String id,
                                        @RequestBody Map<String, Object> updates) {
        try {
            return ResponseEntity.ok(cartService.updateCart(id, updates));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // DELETE /cart/:id
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFromCart(@PathVariable String id) {
        try {
            return ResponseEntity.ok(cartService.deleteFromCart(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private String getCurrentUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
