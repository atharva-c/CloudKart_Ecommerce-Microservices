package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {

    ProductDto createProduct(ProductDto productDto);
    ProductDto updateProduct(Long id, ProductDto productDto);
    void deleteProduct(Long id);
    ProductDto getProductById(Long id);

    ProductDto uploadImage(Long productId, MultipartFile file) throws IOException;

    Page<ProductDto> getAllProduct(int page, int size, String sortBy, String sortDir);
    Page<ProductDto> searchProduct(String keyword, int page, int size);
    Page<ProductDto> filterProducts(Long categoryId, Double minPrice, Double maxPrice, int page, int size);
    Page<ProductDto> advancedFilter(String keyword, Long CategoryId, Double minPrice, Double maxPrice, int page, int size, String sortBy, String sortDir);



}
