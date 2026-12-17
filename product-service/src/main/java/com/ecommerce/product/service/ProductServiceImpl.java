package com.ecommerce.product.service;

import com.ecommerce.product.Mapper.ProductMapper;
import com.ecommerce.product.dto.ProductDto;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final String uploadDir = System.getProperty("user.dir")+ "uploads/products";

    @Override
    public ProductDto createProduct(ProductDto productDto) {
        Category category = null;
        if(productDto.getCategoryId() != null){
            category = new Category();
            category.setId(productDto.getCategoryId());
        }
        Product product = productMapper.toProductEntity(productDto, category);
        Product saved = productRepository.save(product);

        return productMapper.toProductDto(saved);
    }

    @Override
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setDiscountPrice(productDto.getDiscountPrice());
        if(productDto.getCategoryId() != null){
            Category category = new Category();
            category.setId(productDto.getCategoryId());
            product.setCategory(category);
        }
        return  productMapper.toProductDto(productRepository.save(product));
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        return productMapper.toProductDto(product);
    }

    @Override
    public ProductDto uploadImage(Long productId, MultipartFile file) throws IOException {
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        if(file.isEmpty()){
            throw new RuntimeException("Image file is Empty");
        }
        long maxSize = 2*1024*1024;
        if(file.getSize() > maxSize){
            throw new RuntimeException("Image file should be less than 2Mb");
        }
        List<String> allowedType = List.of("image/jpeg", "image/jpg", "image/png");
        if(!allowedType.contains(file.getContentType())){
            throw new RuntimeException("Image file should be in jpeg/jpg/png format");
        }
        String originalName = file.getOriginalFilename();
        if(originalName == null || !originalName.contains(".")){
            throw new RuntimeException("Invalid file name");
        }
        String ext = originalName.substring(originalName.lastIndexOf(".")+1).toLowerCase();
        List<String> allowedExt = List.of("jpg", "jpeg", "png");
        if(!allowedExt.contains(ext)){
            throw new RuntimeException("Invalid image extension");
        }

        File folder = new File(uploadDir);
        if(!folder.exists()){
            folder.mkdirs();
        }
        String fileName = UUID.randomUUID().toString() + "." + ext;
        Path filePath = Paths.get(uploadDir+fileName);
        Files.write(filePath, file.getBytes());
        String imageUrl = "/products/images/" + fileName;
        product.setImageUrl(imageUrl);
        Product savedProduct = productRepository.save(product);
        return productMapper.toProductDto(savedProduct);
    }

    @Override
    public Page<ProductDto> getAllProduct(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")? Sort.by(sortBy).ascending(): Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.findAll(pageable);
        return productPage.map(productMapper::toProductDto);
    }

    @Override
    public Page<ProductDto> searchProduct(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage = productRepository.searchProducts(keyword, pageable);
        return productPage.map(productMapper::toProductDto);
    }

    @Override
    public Page<ProductDto> filterProducts(Long categoryId, Double minPrice, Double maxPrice, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage = productRepository.advanceFilter(null, categoryId, minPrice, maxPrice, pageable);
        return productPage.map(productMapper::toProductDto);
    }

    @Override
    public Page<ProductDto> advancedFilter(String keyword, Long CategoryId, Double minPrice, Double maxPrice, int page, int size, String sortBy, String sortDir) {
        return null;
    }
}
