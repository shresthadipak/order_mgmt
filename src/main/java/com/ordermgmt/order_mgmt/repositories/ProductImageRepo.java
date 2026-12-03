package com.ordermgmt.order_mgmt.repositories;

import com.ordermgmt.order_mgmt.entities.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageRepo extends JpaRepository<ProductImage, Long> {
}
