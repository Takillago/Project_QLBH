package com.project.shopapp.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import lombok.*;

@Builder
@Data // to String
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderDetailDTO {

    @JsonProperty("order_id")
    @Min(value = 1, message = "order Id không được để trống")
    private Long orderId;

    @JsonProperty("product_id")
    @Min(value = 1, message = "product Id không được để trống")
    private Long productId;

    @Min(value = 0, message = "price phải >= 0")
    private Float price;

    @JsonProperty("number_of_product")
    @Min(value = 1, message = "number Of Products phải >= 1")
    private Integer numberOfProducts;

    @JsonProperty("total_money")
    @Min(value = 0, message = "total Money phải >= 0")
    private Float totalMoney;

    private String color;
}
