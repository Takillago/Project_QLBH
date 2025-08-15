package com.project.shopapp.controllers;

import com.github.javafaker.Faker;
import com.project.shopapp.FakeShoeNames.ShoeNames;
import com.project.shopapp.Services.IProductService;
import com.project.shopapp.components.LocalizationUtils;
import com.project.shopapp.dtos.ProductImageDTO;
import com.project.shopapp.dtos.ProductImageUploadDTO;
import com.project.shopapp.dtos.ProductsDTO;
import com.project.shopapp.models.Product;
import com.project.shopapp.models.ProductImage;
import com.project.shopapp.responses.ProductListResponse;
import com.project.shopapp.responses.ProductResponse;
import com.project.shopapp.utils.MessageKeys;
import jakarta.validation.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("${api.prefix}/Products") //
@RequiredArgsConstructor

public class ProductController {

//    @PostMapping(value = "", consumes = "multipart/form-data")
//    public ResponseEntity<?> insertProduct(
//            @RequestParam("name") String name,
//            @RequestParam("description") String description,
//            @RequestParam("price") Double price,
//            @RequestParam("stock") Integer stock,
//            @RequestParam("brand_id") Integer brandId,
//            @RequestParam("category_id") Integer categoryId,
//            @RequestPart(value = "file", required = false) MultipartFile file) {
//
//        try {
//            // Kiểm tra nếu file không null thì xử lý
//            if (file != null) {
//                // Kiểm tra kích thước file (không quá 10MB)
//                if (file.getSize() > 10 * 1024 * 1024) {
//                    return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
//                            .body("File quá lớn! Không được quá 10MB.");
//                }
//                // Kiểm tra loại file (chỉ nhận ảnh)
//                String contentType = file.getContentType();
//                if (contentType == null || !contentType.startsWith("image/")) {
//                    return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
//                            .body("File phải là ảnh (JPEG, PNG, ...)");
//                }
//                String filename = storeFile(file);
//            }
//
//            // Trả về kết quả thành công
//            return ResponseEntity.ok("Sản phẩm được tạo thành công: " + name);
//
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Lỗi xử lý: " + e.getMessage());
//        }
//    }
//-------------------------------------------------------------------------------------------
    private final IProductService productService;
    private final LocalizationUtils localizationUtils;

    @PostMapping(value = "")
    public ResponseEntity<?> insertCategories(
            @RequestBody @Valid ProductsDTO productsDTO,
            BindingResult result) {
        try {
            if (result.hasErrors()){
                List<String> errormessage = result.getFieldErrors()
                        .stream()
                        .map(FieldError::getDefaultMessage)
                        .toList();
                return ResponseEntity.badRequest().body(errormessage);
            }
            Product newProduct = productService.createProduct(productsDTO);

            return ResponseEntity.ok(newProduct);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
//  ---------------------------------------------------------------------------------------------
//    // Upload ảnh cho sản phẩm
//    @PostMapping(value = "uploads/{id}"
//            , consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public ResponseEntity<?> uploadImages(
//            @PathVariable("id") Long ProductId,
//            @PathVariable("files") List<MultipartFile> files
//
//    ){
//        try {
//            Product existingProduct = productService.getProductById(ProductId);
//            files = files == null ? new ArrayList<MultipartFile>() : files;
//            if (files.size() > ProductImage.MAXIMUM_IMAGES_PER_PRODUCT ){
//                return ResponseEntity.badRequest().body("Chỉ được upload tối đa 5 file !");
//            }
//            List<ProductImage> productImages = new ArrayList<>();
//            for (MultipartFile file : files){
//                if (file.getSize() == 0){
//                    continue;
//                }
//                if (file.getSize()>10 * 1024 * 1024) {
//                    return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
//                            .body("File Quá Lớn ! Không quá 10MB !");
//                }
//                String contentType = file.getContentType();
//
//                if (contentType == null || !contentType.startsWith("image/")){
//                    return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
//                            .body("file UNSUPPORTED !!!");
//                }
//                // lưu file và cập nhật ảnh trong DTO
//                String filename = storeFile(file);
//                // lưu file vào đối tượng products trong DB
//                ProductImage productImage = productService.createProductImage(  // lưu vào bảng product_image
//                        existingProduct.getId(),
//                        ProductImageDTO.builder()
//                                .imageUrl(filename)
//                                .build()
//                );
//                productImages.add(productImage);
//            }
//            return ResponseEntity.ok().body(productImages);
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//
//    }
   // Upload ảnh cho sản phẩm
    @PostMapping(value = "uploads/{id}"
            , consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadImages(
            @PathVariable("id") Long productId,
            @ModelAttribute ProductImageUploadDTO uploadDTO
    ) {
        try {
            Product existingProduct = productService.getProductById(productId);
            List<MultipartFile> files = uploadDTO.getFiles();
            files = files == null ? new ArrayList<>() : files;

            if (files.size() > ProductImage.MAXIMUM_IMAGES_PER_PRODUCT) {
                return ResponseEntity.badRequest().body(
                        localizationUtils.getLocalizedMessage(MessageKeys.UPLOAD_IMAGE_MAX_5
                        ));
            }

            List<ProductImage> productImages = new ArrayList<>();
            for (MultipartFile file : files) {
                if (file.getSize() == 0) continue;

                if (file.getSize() > 10 * 1024 * 1024) {
                    return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                            .body(localizationUtils.getLocalizedMessage(MessageKeys.UPLOAD_IMAGE_FILE_LARGE));
                }

                String contentType = file.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                            .body(localizationUtils.getLocalizedMessage(MessageKeys.UPLOAD_IMAGE_FILE_MUST_BE_IMAGE));
                }

                String filename = storeFile(file);
                // Lưu file vào đối tượng ProductImage trong DB
                ProductImage productImage = productService.createProductImage(
                        existingProduct.getId(),
                        ProductImageDTO.builder()
                                .imageUrl(filename)
                                .build()
                );
                productImages.add(productImage);
            }

            return ResponseEntity.ok().body(productImages);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/images/{imageName}")
    public ResponseEntity<?> viewImage(@PathVariable String imageName){
        try {
            java.nio.file.Path imagepath = Paths.get("uploads/", imageName);
            UrlResource resource = new UrlResource(imagepath.toUri());

            if (resource.exists()&& resource.isReadable()){
                return ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_JPEG)
                        .body(resource);
            }else {
                return ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_PNG)
                        .body(new UrlResource(Paths.get("uploads/notfound.png").toUri()));
//                return ResponseEntity.notFound().build();
            }
        }catch (Exception e){
            return ResponseEntity.notFound().build();
        }

    }

    private String storeFile(MultipartFile file) throws IOException{
        if (!isImageFile(file) || file.getOriginalFilename() == null){
            throw new IOException("File không phải là ảnh hoặc tên file không hợp lệ");

        }
        String filename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        String uniqueFilename = UUID.randomUUID().toString() +"_"+ filename;
        java.nio.file.Path uploadDir = Paths.get("uploads");
        if (!Files.exists(uploadDir)){
            Files.createDirectories(uploadDir);
        }
        java.nio.file.Path destination = Paths.get(uploadDir.toString(),uniqueFilename);
        Files.copy(file.getInputStream(),destination, StandardCopyOption.REPLACE_EXISTING);
        return  uniqueFilename;
    }

    private boolean isImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && contentType.startsWith("image/");
    }


    @GetMapping("")   //http://localhost:8088/api/v1/Products?page=1&limit=10
    public ResponseEntity<ProductListResponse> getAllProducts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0", name = "category_id") Optional<Long> categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit
    ){
        Long categoryIdValue = categoryId.orElse(0L);
        PageRequest pageRequest = PageRequest.of(
                page, limit,
                //Sort.by("createdAt").descending()
                Sort.by("id").ascending()

        );
        Page<ProductResponse> productpage = productService.getAllProducts(keyword,categoryIdValue,pageRequest);
        // tổng số trang
        int totalPages = productpage.getTotalPages();
        List<ProductResponse> products = productpage.getContent();
        return ResponseEntity.ok(ProductListResponse
                .builder()
                .products(products)
                .totalPages(totalPages)
                .build());
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductsById (@PathVariable ("id") Long productsId){
        try {
            Product existingProduct =productService.getProductById(productsId);
            return ResponseEntity.ok(ProductResponse.fromProduct(existingProduct));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateProducts(@PathVariable long id,
    @RequestBody ProductsDTO productsDTO){
        try {
            Product updatedProduct = productService.updateProduct(id, productsDTO);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProducts(@PathVariable long id){
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok("Product deleted successfully "+ id);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

//    @GetMapping("/by-ids")
//    public ResponseEntity<?> getProductsByIds(@RequestParam("ids") String ids){
//        try {
//            List<Long> productIds = Arrays.stream(ids.split(","))
//                    .map(Long::parseLong)
//                    .collect(Collectors.toList());
//
//            List<Product> products = productService.findProductsByIds(productIds);
//
//            // Chuyển đổi mỗi Product sang ProductResponse
//            List<ProductResponse> productResponses = products.stream()
//                    .map(ProductResponse::fromProduct)
//                    .collect(Collectors.toList());
//
//            return ResponseEntity.ok(productResponses);
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }

    @GetMapping("/by-ids")
    public ResponseEntity<?> getProductsByIds(@RequestParam("ids") String ids){
        try {
            // tách chuỗi ids thành danh sách các ID mảng số nguyên
            List<Long> productIds = Arrays.stream(ids.split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            List<Product> products = productService.findProductsByIds(productIds);
            return ResponseEntity.ok(products);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Tạo sản phẩm giả
//    @PostMapping("/generateFakeProducts")
    public ResponseEntity<String> generateFakeProducts() {
        Faker faker = new Faker();
        List<ProductsDTO> products = new ArrayList<>();
        for (int i = 0; i < 100 ; i++){
            String productName = ShoeNames.getShoeNames()
                    .get(faker.number().numberBetween(0, ShoeNames.getShoeNames().size()));
            // Kiểm tra xem sản phẩm đã tồn tại hay chưa
//            if (productService.existsByName(productName)){
//                continue;
//            }
            ProductsDTO productsDTO = ProductsDTO.builder()
                    .name(productName)
                    .price((float)faker.number().numberBetween(100, 100000))
                    .imageUrl("")
                    .description("Giày " + productName + " chất lượng cao, thời trang và phong cách.")
                    .brandId((long)faker.number().numberBetween(1, 8))
                    .categoryId((long)faker.number().numberBetween(1, 15))
                    .build();
            try {
                productService.createProduct(productsDTO);
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }
        return ResponseEntity.ok("Fake products generated successfully!");
    }
}
