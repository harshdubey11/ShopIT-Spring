package com.shopit.controller;

import com.shopit.model.Order;
import com.shopit.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // POST /orders
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Order order) {
        try {
            String userId = getCurrentUserId();
            order.setUserId(userId);
            return ResponseEntity.status(201).body(orderService.createOrder(order));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // GET /orders/own
    @GetMapping("/own")
    public ResponseEntity<?> getMyOrders() {
        try {
            String userId = getCurrentUserId();
            return ResponseEntity.ok(orderService.getOrdersByUser(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // GET /orders  (admin: all orders with sort + pagination)
    @GetMapping
    public ResponseEntity<?> getAllOrders(
            @RequestParam(name = "_sort", required = false) String sort,
            @RequestParam(name = "_order", required = false) String order,
            @RequestParam(name = "_page", required = false) Integer page,
            @RequestParam(name = "_limit", required = false) Integer limit) {
        try {
            Map<String, Object> result = orderService.getAllOrders(sort, order, page, limit);
            return ResponseEntity.ok()
                    .header("X-Total-Count", String.valueOf(result.get("total")))
                    .body(result.get("data"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // PATCH /orders/:id
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable String id,
                                         @RequestBody Map<String, Object> updates) {
        try {
            return ResponseEntity.ok(orderService.updateOrder(id, updates));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // DELETE /orders/:id
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable String id) {
        try {
            return ResponseEntity.ok(orderService.deleteOrder(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private String getCurrentUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
