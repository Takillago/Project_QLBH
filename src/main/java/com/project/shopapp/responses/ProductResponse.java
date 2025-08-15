package com.project.shopapp.responses;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.project.shopapp.models.Product;
import com.project.shopapp.models.ProductImage;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

// to String
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductResponse extends BaseResponse {

    @JsonProperty("id")
    private Long id;

    private String name;

    private Float price;

    @JsonProperty("image_url")
    private String imageUrl;

    private String description;

    @JsonProperty("brand_id")
    private Long brandId;

    @JsonProperty("category_id")
    private Long categoryId;

    @JsonProperty("product_images")
    private List<ProductImageResponse> productImages = new ArrayList<>();

    public static ProductResponse fromProduct(Product product) {
        List<ProductImageResponse> imageResponses = new ArrayList<>();
        if (product.getProductImages() != null) {
            for (ProductImage productImage : product.getProductImages()) {
                ProductImageResponse imageResponse = ProductImageResponse.fromProductImage(productImage);
                imageResponses.add(imageResponse);
            }
        }
        ProductResponse productResponses = ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .imageUrl(product.getImageUrl())
                .description(product.getDescription())
                .brandId(product.getBrand().getId())
                .categoryId(product.getCategory().getId())
                .productImages(imageResponses)
                .build();
        // Chuyển đổi thành ProductResponses
        productResponses.setCreatedAt(product.getCreatedAt());
        productResponses.setUpdatedAt(product.getUpdatedAt());
        return productResponses;
    }
}
