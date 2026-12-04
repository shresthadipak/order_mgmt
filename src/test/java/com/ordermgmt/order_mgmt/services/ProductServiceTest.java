package com.ordermgmt.order_mgmt.services;

import com.ordermgmt.order_mgmt.dto.ProductDto;
import com.ordermgmt.order_mgmt.entities.Category;
import com.ordermgmt.order_mgmt.entities.Product;
import com.ordermgmt.order_mgmt.repositories.ProductImageRepo;
import com.ordermgmt.order_mgmt.repositories.ProductRepo;
import com.ordermgmt.order_mgmt.services.impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepo productRepo;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    @Mock
    private ProductImageRepo productImageRepo;

    @Test
    void shouldCreateProductSuccessfully(){

        // 1. Arrange: Prepare test objects
        Product inputProduct = new Product();
        Product mappedProduct = new Product();
        Product savedProduct = new Product();
        Product responseProduct = new Product();

        List<MultipartFile> productImages = List.of();

        // Mock ModelMapper's first mapping
        when(modelMapper.map(inputProduct, Product.class))
                .thenReturn(mappedProduct);

        // Mock repository save operation
        when(productRepo.save(mappedProduct))
                .thenReturn(savedProduct);

        // Mock ModelMapper's second mapping
        when(modelMapper.map(savedProduct, Product.class))
                .thenReturn(responseProduct);

        // 2. Act: Execute actual service method
        Product result = productService.addNewProduct(inputProduct, productImages);

        // 3. Assert: Verify the result
        assertNotNull(result);
        assertSame(responseProduct, result);

        // verify method calls
        verify(modelMapper).map(inputProduct, Product.class);
        verify(productRepo).save(mappedProduct);
        verify(productImageRepo).saveAll(anyList());
        verify(modelMapper).map(savedProduct, Product.class);
    }

    @Test
    void shouldGetAllProductsSuccessfully(){

        //Arrange
        Product product1 = new Product();
        Product product2 = new Product();

        ProductDto productDto1 = new ProductDto();
        ProductDto productDto2 = new ProductDto();

        List<Product> getAllProducts = List.of(product1, product2);

        when(productRepo.findAllByOrderByProductIdDesc())
                .thenReturn(getAllProducts);

        when(modelMapper.map(product1, ProductDto.class))
                .thenReturn(productDto1);

        when(modelMapper.map(product2, ProductDto.class))
                .thenReturn(productDto2);

        //Act
        List<ProductDto> result = productService.getAllProducts();

        //Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(productDto1, result.get(0));
        assertEquals(productDto2, result.get(1));

        verify(productRepo, times(1)).findAllByOrderByProductIdDesc();
        verify(modelMapper, times(2)).map(any(Product.class), eq(ProductDto.class));
    }

    @Test
    void shouldGetProductById(){

        //Arrange
        Integer productId = 1;
        Product product = new Product();

        when(productRepo.findById(productId))
                .thenReturn(Optional.of(product));

        // Act
        Product result = productService.getProductById(productId);

        //Assert
        assertNotNull(result);
        assertEquals(product, result);

        verify(productRepo, times(1)).findById(productId);
    }

    @Test
    void shouldUpdateProductSuccessfully(){

        // Arrange
        Integer productId = 1;

        Category existingCategory = new Category();
        existingCategory.setCategoryId(1);
        existingCategory.setCategoryName("Pipes");

        Product existingProduct = new Product();
        existingProduct.setName("Product A");
        existingProduct.setPrice(1000);
        existingProduct.setSelling_price(1200);
        existingProduct.setStock_qty(100);
        existingProduct.setDescription("XXX");
        existingProduct.setCategory(existingCategory);


        Category updateCategory = new Category();
        updateCategory.setCategoryId(2);
        updateCategory.setCategoryName("Basin");

        Product updateProduct = new Product();
        updateProduct.setName("Product B");
        updateProduct.setPrice(1100);
        updateProduct.setSelling_price(1300);
        updateProduct.setStock_qty(90);
        updateProduct.setDescription("ZZZ");
        updateProduct.setCategory(updateCategory);

        when(productRepo.findById(productId))
                .thenReturn(Optional.of(existingProduct));

        when(productRepo.save(existingProduct))
                .thenReturn(existingProduct);

        when(modelMapper.map(existingProduct, Product.class))
                .thenReturn(existingProduct);

        //Act
        Product result = productService.editProduct(updateProduct, productId);

        //Assert
        assertNotNull(result);
        assertEquals("Product B", result.getName());
        assertEquals(1100, result.getPrice());
        assertEquals(1300, result.getSelling_price());
        assertEquals(90, result.getStock_qty());
        assertEquals("ZZZ", result.getDescription());

        assertNotNull(result.getCategory());
        assertEquals(2, result.getCategory().getCategoryId());
        assertEquals("Basin", result.getCategory().getCategoryName());

        verify(productRepo, times(1)).findById(productId);
        verify(productRepo, times(1)).save(existingProduct);
    }

    @Test
    void shouldDeleteProduct(){

        //Arrange
        Integer productId = 1;

        Product product = new Product();

        when(productRepo.findById(productId))
                .thenReturn(Optional.of(product));

        //Act
        productService.deleteProduct(productId);

        //Assert
        verify(productRepo, times(1)).findById(productId);
        verify(productRepo, times(1)).delete(product);
    }

}
