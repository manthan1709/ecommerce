package com.manthan.ecommerce.repository;

import com.manthan.ecommerce.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByNameIgnoreCase(String name);

}

