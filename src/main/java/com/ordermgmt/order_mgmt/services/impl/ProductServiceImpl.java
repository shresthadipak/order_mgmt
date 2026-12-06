package com.ordermgmt.order_mgmt.services.impl;

import com.ordermgmt.order_mgmt.dto.ProductDto;
import com.ordermgmt.order_mgmt.dto.ProductImageDto;
import com.ordermgmt.order_mgmt.entities.Product;
import com.ordermgmt.order_mgmt.entities.ProductImage;
import com.ordermgmt.order_mgmt.repositories.ProductImageRepo;
import com.ordermgmt.order_mgmt.repositories.ProductRepo;
import com.ordermgmt.order_mgmt.services.FileStorageService;
import com.ordermgmt.order_mgmt.services.ProductService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ssl.SslProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    public List<ProductImageDto> getProductImages(Integer productId){
        List<ProductImage> productImages = productImageRepo.findByProductProductId(productId);

        return productImages.stream()
                .map(image ->
                        this.modelMapper.map(image, ProductImageDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void editProductImage(Integer productId, List<MultipartFile> productImages, List<Long> deleteImageIds){
        //Find the product image
        Product product = productRepo.findById(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found")
                );

        // Delete selected existing images
        if(deleteImageIds != null){
            for(Long imageId : deleteImageIds){
                ProductImage productImage = productImageRepo.findById(imageId)
                        .orElseThrow(() ->
                                new RuntimeException("Product Image not found")
                        );

                //Make sure this image belongs to this product
                if(!productImage.getProduct().getProductId().equals(productId)){
                    throw new RuntimeException("Invalid Image");
                }

                // Delete physical file
                fileStorageService.delete(productImage.getImagePath());

                // Delete database record
                productImageRepo.delete(productImage);
            }
        }

        //prepare product images
        List<ProductImage> imagesRecords = new ArrayList<>();

        //upload new images
        if(productImages != null){
            for(MultipartFile file : productImages){

                if(file == null || file.isEmpty()){
                    continue;
                }

                //save physical file
                String imagePath = fileStorageService.store(file, "products");

                //create database record
                ProductImage productImage = new ProductImage();
                productImage.setProduct(product);
                productImage.setImagePath(imagePath);

                imagesRecords.add(productImage);
            }
        }

        if(!imagesRecords.isEmpty()){
            //Save image information in db
            this.productImageRepo.saveAll(imagesRecords);
        }

    }

    @Override
    public void deleteProduct(Integer productId){
        Product product = this.productRepo.findById(productId).orElseThrow();

        //Get all product images
        List<ProductImage> productImages = productImageRepo.findByProductProductId(productId);

        // Delete selected existing images
        for(ProductImage productImage: productImages){
            // Delete physical file
            fileStorageService.delete(productImage.getImagePath());

            // Delete database record
            productImageRepo.delete(productImage);
        }

        // Delete Product
        this.productRepo.delete(product);
    }

    @Override
    public Product getProductById(Integer productId){
        Product product = this.productRepo.findById(productId).orElseThrow();
        return product;
    }

    @Override
    public Map<Integer, String> getRandomProductImages(){
        List<ProductImage> images =
                productImageRepo.findRandomImagesForAllProducts();

        Map<Integer, String> productImages = new HashMap<>();

        for(ProductImage image : images){
            productImages.put(
                    image.getProduct().getProductId(),
                    image.getImagePath()
            );
        }

        return  productImages;
    }
}
