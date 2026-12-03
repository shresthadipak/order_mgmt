package com.ordermgmt.order_mgmt.services.impl;

import com.ordermgmt.order_mgmt.dto.ProductDto;
import com.ordermgmt.order_mgmt.entities.Product;
import com.ordermgmt.order_mgmt.entities.ProductImage;
import com.ordermgmt.order_mgmt.repositories.ProductImageRepo;
import com.ordermgmt.order_mgmt.repositories.ProductRepo;
import com.ordermgmt.order_mgmt.services.FileStorageService;
import com.ordermgmt.order_mgmt.services.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ssl.SslProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private ProductImageRepo productImageRepo;

    @Override
    public List<ProductDto>  getAllProducts(){
        List<Product> allproducts = this.productRepo.findAllByOrderByProductIdDesc();
        List<ProductDto> productDtos= allproducts.stream()
                .map(product-> this.modelMapper.map(product, ProductDto.class))
                .collect(Collectors.toList());
        return productDtos;
    }

    @Override
    public Product addNewProduct(Product product, List<MultipartFile> productImages){
        // 1. Map the product information
        Product productInfo = this.modelMapper.map(product, Product.class);

        //2. Save the product
        Product newProduct = this.productRepo.save(productInfo);

        // 3. prepare product images
        List<ProductImage> imagesRecords = new ArrayList<>();

        //4. upload multiple images
        for(MultipartFile image: productImages){

            String imagePath = fileStorageService.store(image, "products");

            ProductImage productImage = new ProductImage();
            productImage.setProduct(newProduct);
            productImage.setImagePath(imagePath);

            imagesRecords.add(productImage);
        }

        //5. Save image information in db
        this.productImageRepo.saveAll(imagesRecords);

        return this.modelMapper.map(newProduct, Product.class);
    }

    @Override
    public Product editProduct(Product product, Integer productId){
        Product productInfo = this.productRepo.findById(productId).orElseThrow();
        productInfo.setName(product.getName());
        productInfo.setPrice(product.getPrice());
        productInfo.setSelling_price(product.getSelling_price());
        productInfo.setStock_qty(product.getStock_qty());
        productInfo.setDescription(product.getDescription());
        productInfo.setCategory(product.getCategory());

        Product updateProduct = this.productRepo.save(productInfo);
        return this.modelMapper.map(updateProduct, Product.class);
    }

    @Override
    public void deleteProduct(Integer productId){
        Product product = this.productRepo.findById(productId).orElseThrow();
        this.productRepo.delete(product);
    }

    @Override
    public Product getProductById(Integer productId){
        Product product = this.productRepo.findById(productId).orElseThrow();
        return product;
    }
}
