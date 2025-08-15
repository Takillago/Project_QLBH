package com.project.shopapp.Services;

import com.project.shopapp.dtos.BrandDTO;
import com.project.shopapp.models.Brand;

import java.util.List;

public interface IBrandService {
    Brand createBrand(BrandDTO brand);

    Brand getBrandById(Long id);

    List<Brand> getAllbrands();

    Brand updatebrand(Long brandid, BrandDTO brand);

    void deletebrand(Long id);
}
