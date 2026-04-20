package com.shopit.service;

import com.shopit.model.Product;
import com.shopit.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final MongoTemplate mongoTemplate;

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product getProductById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product updateProduct(String id, Map<String, Object> updates) {
        Product product = getProductById(id);
        if (updates.containsKey("title"))              product.setTitle((String) updates.get("title"));
        if (updates.containsKey("description"))        product.setDescription((String) updates.get("description"));
        if (updates.containsKey("price"))              product.setPrice(((Number) updates.get("price")).doubleValue());
        if (updates.containsKey("discountPercentage")) product.setDiscountPercentage(((Number) updates.get("discountPercentage")).doubleValue());
        if (updates.containsKey("rating"))             product.setRating(((Number) updates.get("rating")).doubleValue());
        if (updates.containsKey("stock"))              product.setStock(((Number) updates.get("stock")).intValue());
        if (updates.containsKey("brand"))              product.setBrand((String) updates.get("brand"));
        if (updates.containsKey("category"))           product.setCategory((String) updates.get("category"));
        if (updates.containsKey("thumbnail"))          product.setThumbnail((String) updates.get("thumbnail"));
        if (updates.containsKey("deleted"))            product.setDeleted((Boolean) updates.get("deleted"));
        return productRepository.save(product);
    }

    /**
     * Mirrors Express fetchAllProducts:
     * - admin flag controls soft-delete filter
     * - search by title prefix (regex, case-insensitive)
     * - filter by category and brand
     * - sort by any field asc/desc
     * - paginate with _page and _limit
     * Returns: Map with "data" list and "total" count
     */
    public Map<String, Object> getAllProducts(Boolean admin, String search,
                                              String category, String brand,
                                              String sort, String order,
                                              Integer page, Integer limit) {
        Query query = new Query();

        // Soft-delete filter (unless admin)
        if (admin == null || !admin) {
            query.addCriteria(Criteria.where("deleted").ne(true));
        }

        if (search != null && !search.isBlank()) {
            Pattern pattern = Pattern.compile("^" + Pattern.quote(search), Pattern.CASE_INSENSITIVE);
            query.addCriteria(Criteria.where("title").regex(pattern));
        }
        if (category != null && !category.isBlank()) {
            query.addCriteria(Criteria.where("category").is(category));
        }
        if (brand != null && !brand.isBlank()) {
            query.addCriteria(Criteria.where("brand").is(brand));
        }

        long total = mongoTemplate.count(query, Product.class);

        if (sort != null && order != null) {
            Sort.Direction direction = "desc".equalsIgnoreCase(order) ?
                    Sort.Direction.DESC : Sort.Direction.ASC;
            query.with(Sort.by(direction, sort));
        }

        if (page != null && limit != null) {
            query.skip((long) limit * (page - 1)).limit(limit);
        }

        List<Product> products = mongoTemplate.find(query, Product.class);
        return Map.of("data", products, "total", total);
    }
}
