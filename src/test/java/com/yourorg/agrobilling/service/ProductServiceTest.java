package com.yourorg.agrobilling.service;

import com.yourorg.agrobilling.entity.Product;
import com.yourorg.agrobilling.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @InjectMocks private ProductService productService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createProduct_savesAndReturns() {
        var p = new Product();
        p.setName("Fert");

        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        Product created = productService.create(p);

        assertThat(created).isNotNull();
        assertThat(created.getId()).isEqualTo(1L);
        verify(productRepository).save(p);
    }

    @Test
    void reduceStock_decrementsAndSaves() {
        var p = new Product();
        p.setId(2L);
        p.setStockQty(10);

        when(productRepository.findById(2L)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        // call your service method name (your service has reduceStock)
        productService.reduceStock(2L, 3);

        // verify saved with decreased qty
        verify(productRepository).save(argThat(pr -> pr.getStockQty() == 7));
    }

    @Test
    void reduceStock_insufficient_throws() {
        var p = new Product();
        p.setId(3L);
        p.setStockQty(1);
        when(productRepository.findById(3L)).thenReturn(Optional.of(p));

        assertThatThrownBy(() -> productService.reduceStock(3L, 5))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Insufficient stock");
    }

    @Test
    void increaseStock_incrementsAndSaves() {
        var p = new Product();
        p.setId(4L);
        p.setStockQty(2);
        when(productRepository.findById(4L)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        productService.increaseStock(4L, 5);

        verify(productRepository).save(argThat(pr -> pr.getStockQty() == 7));
    }
}
