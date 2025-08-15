package com.project.shopapp.repositories;

import com.project.shopapp.models.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    
}
