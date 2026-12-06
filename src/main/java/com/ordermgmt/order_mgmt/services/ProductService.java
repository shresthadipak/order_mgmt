package com.ordermgmt.order_mgmt.services;

import com.ordermgmt.order_mgmt.dto.ProductDto;
import com.ordermgmt.order_mgmt.dto.ProductImageDto;
import com.ordermgmt.order_mgmt.entities.Product;
import com.ordermgmt.order_mgmt.entities.ProductImage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface ProductService {
    List<ProductDto> getAllProducts();

    Product addNewProduct(Product product, List<MultipartFile> productImages);

    Product editProduct(Product product, Integer productId);

    List<ProductImageDto> getProductImages(Integer productId);

    void editProductImage(Integer productId, List<MultipartFile> productImages, List<Long> deleteImageIds);

    void deleteProduct(Integer productId);

    Product getProductById(Integer productId);

    Map<Integer, String> getRandomProductImages();
}
