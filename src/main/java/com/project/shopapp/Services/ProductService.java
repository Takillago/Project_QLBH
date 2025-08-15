package com.project.shopapp.Services;


import com.project.shopapp.dtos.ProductImageDTO;
import com.project.shopapp.dtos.ProductsDTO;
import com.project.shopapp.exceptions.DataNotFoundException;
import com.project.shopapp.exceptions.InvalidParamException;
import com.project.shopapp.models.Brand;
import com.project.shopapp.models.Category;
import com.project.shopapp.models.Product;
import com.project.shopapp.models.ProductImage;
import com.project.shopapp.repositories.BrandRepository;
import com.project.shopapp.repositories.CategoryRepository;
import com.project.shopapp.repositories.ProductImageRepository;
import com.project.shopapp.repositories.ProductRepository;
import com.project.shopapp.responses.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService implements IProductService{
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductImageRepository productImageRepository;

    @Override
    public Product createProduct(ProductsDTO productsDTO) throws DataNotFoundException {
        //kiem tra xem category co ton tai hay khong
        Category existingCategory = categoryRepository
                .findById(productsDTO.getCategoryId())
                .orElseThrow(() -> new DataNotFoundException(
                        "Category not found with id: " + productsDTO.getCategoryId()));
        //kiem tra xem brand co ton tai hay khong
        Brand existingBrand = brandRepository
                .findById(productsDTO.getBrandId())
                .orElseThrow(() -> new DataNotFoundException
                        ("Brand not found with id: " + productsDTO.getBrandId()));
        Product newProduct = Product.builder()
                .id(productsDTO.getId())
                .name(productsDTO.getName())
                .price(productsDTO.getPrice())
                .imageUrl(productsDTO.getImageUrl())
                .description(productsDTO.getDescription())
                .brand(existingBrand)
                .category(existingCategory)
                .build();
        return productRepository.save(newProduct);
    }

    @Override
    public Product getProductById(long productId) throws Exception {
        return productRepository.findById(productId)
                .orElseThrow(() -> new DataNotFoundException(
                        "Product not found with id: " + productId));
    }

    @Override
    public List<Product> findProductsByIds(List<Long> productIds) {
        // Lấy danh sách sản phẩm theo danh sách ID
        return productRepository.findProductsByIds(productIds);
    }

    @Override
    public Page<ProductResponse> getAllProducts(String keyword,Long categoryId,PageRequest pageRequest) {
        // Phân trang sản phẩm lấy theo danh sách sản phẩm
        Page<Product> productsPage;
        productsPage = productRepository.searchProducts(categoryId, keyword, pageRequest);
        return productsPage.map(ProductResponse::fromProduct);
    }

    @Override
    public Product updateProduct(long productId, ProductsDTO productsDTO) throws Exception {
        // Kiểm tra xem sản phẩm có tồn tại hay không
        Product existingProduct = getProductById(productId);
        if (existingProduct != null){
            // copy các thuộc tính từ DTO vào Product
            //kiem tra xem category co ton tai hay khong
            Category existingCategory = categoryRepository
                    .findById(productsDTO.getCategoryId())
                    .orElseThrow(() -> new DataNotFoundException(
                            "Category not found with id: " + productsDTO.getCategoryId()));
            //kiem tra xem brand co ton tai hay khong
            Brand existingBrand = brandRepository
                    .findById(productsDTO.getBrandId())
                    .orElseThrow(() -> new DataNotFoundException
                            ("Brand not found with id: " + productsDTO.getBrandId()));

            existingProduct.setName(productsDTO.getName());
            existingProduct.setCategory(existingCategory);
            existingProduct.setBrand(existingBrand);
            existingProduct.setPrice(productsDTO.getPrice());
            existingProduct.setDescription(productsDTO.getDescription());
            existingProduct.setImageUrl(productsDTO.getImageUrl());
            return productRepository.save(existingProduct);
        }

        return null;
    }

    @Override
    public void deleteProduct(long id) {
        //xoa trong database
        //kiem tra xem product co ton tai hay khong
        Optional<Product> Optionalproduct = productRepository.findById(id);
        Optionalproduct.ifPresent(productRepository::delete);
    }

    @Override
    public boolean existsByName(String name) {
        return productRepository.existsByName(name);
    }
    @Override
    public ProductImage createProductImage(
            Long productId
            , ProductImageDTO productImageDTO ) throws Exception {
        Product existingProduct = productRepository
                .findById(productId)
                .orElseThrow(() -> new DataNotFoundException(
                        "Product not found with id: " + productImageDTO.getProductId()));

        ProductImage newProductImage = ProductImage.builder()
                .product(existingProduct)
                .imageUrl(productImageDTO.getImageUrl())
                .build();
        //không cho insert quá nhiều ảnh tối đa = 5
        int size = productImageRepository.findByProductId(productId).size();
        if ( size >= ProductImage.MAXIMUM_IMAGES_PER_PRODUCT) {
            throw new InvalidParamException(
                    "Số lượng ảnh tối đa là 5"
                    + ProductImage.MAXIMUM_IMAGES_PER_PRODUCT);
        }
        return productImageRepository.save(newProductImage);
    }
}
