package com.ordermgmt.order_mgmt.repositories;

import com.ordermgmt.order_mgmt.entities.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductImageRepo extends JpaRepository<ProductImage, Long> {

    @Query(
            value = """
                SELECT DISTINCT ON (product_id) *
                FROM product_images
                ORDER BY product_id, RANDOM()                
                """, nativeQuery = true
    )
    List<ProductImage> findRandomImagesForAllProducts();

    List<ProductImage> findByProductProductId(Integer productId);
}
