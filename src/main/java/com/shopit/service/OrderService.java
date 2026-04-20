package com.shopit.service;

import com.shopit.model.Order;
import com.shopit.model.User;
import com.shopit.repository.OrderRepository;
import com.shopit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final MongoTemplate mongoTemplate;

    public List<Order> getOrdersByUser(String userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order createOrder(Order order) {
        Order saved = orderRepository.save(order);
        // Send confirmation email like Express does
//        userRepository.findById(order.getUserId()).ifPresent(user -> {
//            if (user.getEmail() != null) {
//                emailService.sendMail(
//                        user.getEmail(),
//                        "Order Placed",
//                        emailService.invoiceTemplate(saved)
//                );
//            }
//        });
        return saved;
    }

    public Order deleteOrder(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        orderRepository.deleteById(id);
        return order;
    }

    public Order updateOrder(String id, Map<String, Object> updates) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (updates.containsKey("status"))        order.setStatus((String) updates.get("status"));
        if (updates.containsKey("paymentStatus")) order.setPaymentStatus((String) updates.get("paymentStatus"));
        if (updates.containsKey("paymentMethod")) order.setPaymentMethod((String) updates.get("paymentMethod"));
        if (updates.containsKey("deleted"))       order.setDeleted((Boolean) updates.get("deleted"));
        return orderRepository.save(order);
    }

    /**
     * Mirrors Express fetchAllOrders:
     * - excludes soft-deleted orders
     * - supports sort by field asc/desc
     * - supports pagination via page + limit
     */
    public Map<String, Object> getAllOrders(String sort, String order, Integer page, Integer limit) {
        Query query = new Query(Criteria.where("deleted").ne(true));
        long total = mongoTemplate.count(query, Order.class);

        if (sort != null && order != null) {
            Sort.Direction dir = "desc".equalsIgnoreCase(order) ?
                    Sort.Direction.DESC : Sort.Direction.ASC;
            query.with(Sort.by(dir, sort));
        }

        if (page != null && limit != null) {
            query.skip((long) limit * (page - 1)).limit(limit);
        }

        List<Order> orders = mongoTemplate.find(query, Order.class);
        return Map.of("data", orders, "total", total);
    }

    public void updatePaymentStatus(String orderId, String status) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setPaymentStatus(status);
            orderRepository.save(order);
        });
    }
}
