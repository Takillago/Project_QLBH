package com.project.shopapp.dtos;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductImageUploadDTO {
    private List<MultipartFile> files;
}
