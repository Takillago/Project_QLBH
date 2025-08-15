package com.project.shopapp.controllers;

import com.project.shopapp.Services.BrandService;
import com.project.shopapp.components.LocalizationUtils;
import com.project.shopapp.dtos.BrandDTO;
import com.project.shopapp.models.Brand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/Brands")
@RequiredArgsConstructor
public class BrandsController {
    private final BrandService brandService;
    private final LocalizationUtils localizationUtils;

    @PostMapping("")
    public ResponseEntity<?> createBrands(
            @Valid @RequestBody BrandDTO brandDTO,
            BindingResult result){
        if (result.hasErrors()){
            List<String> errormessage = result.getFieldErrors()
                    .stream()
                    .map(FieldError::getDefaultMessage)
                    .toList();
            return ResponseEntity.badRequest().body(errormessage);
        }
        brandService.createBrand(brandDTO);
        return ResponseEntity.ok("Insert brand Successfully ");
    }

    @GetMapping("")   //http://localhost:8088/api/v1/Brands?page=1&limit=10
    public ResponseEntity<List<Brand>> getAllBrands(
            @RequestParam("page") int page,
            @RequestParam("limit") int limit
    ){
        List<Brand> brands = brandService.getAllbrands();
        return ResponseEntity.ok(brands);
    }


    @PutMapping("/{id}")
    public ResponseEntity<String> updateBrands(
            @PathVariable long id
            ,@Valid @RequestBody BrandDTO brandDTO
    ){
        brandService.updatebrand(id, brandDTO);
        return ResponseEntity.ok("update brands successfully " );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBrands(@PathVariable long id){
        brandService.deletebrand(id);
        return ResponseEntity.ok("this is delete brands  " + id +" successfully");
    }
}
