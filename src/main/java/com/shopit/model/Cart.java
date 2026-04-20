package com.shopit.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "carts")
public class Cart {

    @Id
    private String id;

    @NotNull
    @Positive
    private Integer quantity;

    @NotNull
    private String productId;   // stored as string reference (ObjectId)

    @NotNull
    private String userId;      // stored as string reference (ObjectId)

    // Populated product (not persisted, used in responses)
    private Product product;
}
