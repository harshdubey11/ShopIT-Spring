package com.shopit.model;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "productsNew")
public class Product {

    @Id
    private String id;

    @NotBlank
    @Indexed(unique = true)
    private String title;

    @NotBlank
    private String description;

    @Min(value = 1, message = "wrong min price")
    @Max(value = 10000, message = "wrong max price")
    private Double price;

    @Min(value = 1, message = "wrong min discount")
    @Max(value = 99, message = "wrong max discount")
    private Double discountPercentage;

    @Min(value = 0, message = "wrong min rating")
    @Max(value = 5, message = "wrong max rating")
    private Double rating = 0.0;

    @Min(value = 0, message = "wrong min stock")
    private Integer stock = 0;

    @NotBlank
    private String brand;

    @NotBlank
    private String category;

    @NotBlank
    private String thumbnail;

    @NotEmpty
    private List<String> images;

    private Boolean deleted = false;
}
