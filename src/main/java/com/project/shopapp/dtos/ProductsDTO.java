package com.project.shopapp.dtos;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.util.List;

@Data // to String
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductsDTO {

    @JsonProperty("id")
    private Long id;

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(min = 3, max =200 ,message = "tiêu đề phải khoảng từ 3 cho đến 200 ký tự")
    private String name;

    @Min(value = 0 ,message = "giá phải lớn hơn hoặc bằng 0")
    @Max(value = 100000000,message = "giá không quá 100 triệu")
    private Float price;

    @JsonProperty("image_url")
    private String imageUrl;

    private String description;

    @JsonProperty("brand_id")
    private Long brandId;

    @JsonProperty("category_id")
    private Long categoryId;


}
