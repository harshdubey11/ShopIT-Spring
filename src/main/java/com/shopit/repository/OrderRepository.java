package com.shopit.repository;

import com.shopit.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OrderRepository extends MongoRepository<Order, String> {
    List<Order> findByUserId(String userId);
    List<Order> findByDeletedFalse();
    long countByDeletedFalse();
}
