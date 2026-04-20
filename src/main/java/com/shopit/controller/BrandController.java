package com.shopit.controller;

import com.shopit.model.Brand;
import com.shopit.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;

    // GET /brands
    @GetMapping
    public ResponseEntity<?> getAllBrands() {
        try {
            return ResponseEntity.ok(brandService.getAllBrands());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // POST /brands
    @PostMapping
    public ResponseEntity<?> createBrand(@RequestBody Brand brand) {
        try {
            return ResponseEntity.status(201).body(brandService.createBrand(brand));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
