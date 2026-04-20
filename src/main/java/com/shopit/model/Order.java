package com.shopit.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    @NotEmpty
    private List<Map<String, Object>> items;   // mixed type: [{product, quantity, ...}]

    private Double totalAmount;

    private Integer totalItems;

    @NotNull
    private String userId;                     // ref to User

    @NotBlank
    private String paymentMethod;

    private String paymentStatus = "pending";

    private String status = "pending";

    @NotNull
    private Map<String, Object> selectedAddress;   // mixed address object

    private Boolean deleted = false;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
