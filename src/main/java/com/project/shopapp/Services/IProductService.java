package com.project.shopapp.Services;

import com.project.shopapp.dtos.ProductImageDTO;
import com.project.shopapp.dtos.ProductsDTO;
import com.project.shopapp.models.Product;
import com.project.shopapp.models.ProductImage;
import com.project.shopapp.responses.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface IProductService {
    Product createProduct(ProductsDTO productsDTO) throws Exception;

    Product getProductById(long id) throws Exception;

    List<Product> findProductsByIds(List<Long> productIds);

    Page<ProductResponse> getAllProducts(String keyword, Long categoryId, PageRequest pageRequest);

    Product updateProduct(long productId, ProductsDTO productsDTO) throws Exception;

    void deleteProduct(long id);

    boolean existsByName(String name);

    ProductImage createProductImage(
            Long productId
            , ProductImageDTO productImageDTO ) throws Exception;
}
