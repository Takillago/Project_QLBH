package com.project.shopapp.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Data // to String
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class OrderDTO {

    @JsonProperty("user_id")
    @Min(value = 1, message = "user_id không được để trống")
    private long userId;

    @JsonProperty("fullname")
    private String fullName;

    private String email;

    @JsonProperty("phone_number")
    @NotBlank(message = "phone_number không được để trống")
    private String phoneNumber;

    private String address;

    private String note;

    @JsonProperty("total_money")
    @Min(value = 0, message = "total_money phải >= 0")
    private Float totalMoney;

    @JsonProperty("sipping_method")
    private String sippingMethod;

    @JsonProperty("sipping_address")
    private String sippingAddress;

    @JsonProperty("sipping_date")
    private LocalDate sippingDate;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("cart_items")
    private List<CartItemDTO> cartItems;
}
