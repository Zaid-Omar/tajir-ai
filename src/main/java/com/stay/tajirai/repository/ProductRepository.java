package com.stay.tajirai.repository;

import com.stay.tajirai.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long> {

    Optional<Product> findFirstByNameIgnoreCase(String name);
}
