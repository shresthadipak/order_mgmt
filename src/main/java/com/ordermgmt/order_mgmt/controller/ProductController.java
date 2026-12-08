package com.ordermgmt.order_mgmt.controller;

import com.ordermgmt.order_mgmt.dto.ProductImageDto;
import com.ordermgmt.order_mgmt.entities.Product;
import com.ordermgmt.order_mgmt.entities.ProductImage;
import com.ordermgmt.order_mgmt.services.CategoryService;
import com.ordermgmt.order_mgmt.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@Controller
public class ProductController {

    @Autowired
    public ProductService productService;

    @Autowired
    public CategoryService categoryService;


    @GetMapping("/product")
    public String getALlProducts(Model model){
        model.addAttribute("pageTitle", "Product");
        model.addAttribute("productList", productService.getAllProducts());
        model.addAttribute("categoryList", categoryService.getAllCategories());
        model.addAttribute("product", new Product());
        model.addAttribute("productImages", productService.getRandomProductImages());
        return "backend/product/index";
    }

    @PostMapping("/addProduct")
    public String addProduct(@ModelAttribute("product")Product product,
                             @RequestParam("product_images") List<MultipartFile> productImages){
        //save a product data to db
        productService.addNewProduct(product, productImages);
        return "redirect:/product";
    }

    @GetMapping("/product/{productId}")
    @ResponseBody
    public Product getProductDetail(@PathVariable Integer productId){
        return productService.getProductById(productId);
    }

    @PostMapping("/editProduct")
    public String editProduct(@ModelAttribute("product") Product product){
        //update a product data of db
        Integer productId = product.getProductId();
        productService.editProduct(product, productId);
        return "redirect:/product";
    }

    @GetMapping("/getProductImages/{productId}")
    @ResponseBody
    public List<ProductImageDto> getProductImages(@PathVariable Integer productId){
        return productService.getProductImages(productId);
    }

    @PostMapping("/editProductImages")
    public String editProductImages(
            @RequestParam("productId") Integer productId,

            @RequestParam(value = "product_images", required = false)
            List<MultipartFile> productImages,

            @RequestParam(value = "deleteImageIds", required = false)
            List<Long> deleteImageIds
    ) {

        productService.editProductImage(
                productId,
                productImages,
                deleteImageIds
        );

        return "redirect:/product";
    }

    @DeleteMapping("/deleteProduct/{productId}")
    @ResponseBody
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer productId){
        productService.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }

}
