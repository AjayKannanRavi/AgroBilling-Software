package com.yourorg.agrobilling.service;

import com.yourorg.agrobilling.dto.CreateBillRequest;
import com.yourorg.agrobilling.entity.*;
import com.yourorg.agrobilling.repository.BillRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    @Mock private BillRepository billRepository;
    @Mock private ProductService productService;
    @Mock private CustomerService customerService;
    @Mock private PaymentService paymentService;

    @InjectMocks private BillingService billingService;

    private Product sampleProduct(long id, int stock, double price, double gst) {
        Product p = new Product();
        p.setId(id);
        p.setName("Fert-" + id);
        p.setStockQty(stock);
        p.setSellingPrice(price);
        p.setGstPercent(gst);
        return p;
    }

    private Customer sampleCustomer(long id, String name) {
        Customer c = new Customer();
        c.setId(id);
        c.setName(name);
        c.setOutstandingBalance(0.0);
        return c;
    }

    @Test
    void createBill_success_decrementsStock_and_savesBill() {
        // arrange
        Product p1 = sampleProduct(1L, 10, 100.0, 12.0);
        Customer existingCustomer = sampleCustomer(1L, "Ram");

        when(productService.get(1L)).thenReturn(p1);
        when(customerService.get(1L)).thenReturn(existingCustomer);

        // make billRepository.save return the same Bill with an id set
        Answer<Bill> saveAnswer = invocation -> {
            Bill arg = invocation.getArgument(0);
            arg.setId(100L);
            return arg;
        };
        when(billRepository.save(any(Bill.class))).thenAnswer(saveAnswer);

        // build request (uses external DTO)
        CreateBillRequest req = new CreateBillRequest();
        req.setCustomerId(1L);
        req.setPaymentMode("CASH");
        req.setPaidAmount(200.0);

        CreateBillRequest.Item it = new CreateBillRequest.Item();
        it.setProductId(1L);
        it.setQty(2);
        req.setItems(List.of(it));

        // act
        Bill saved = billingService.createBill(req);

        // assert
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isEqualTo(100L);
        assertThat(saved.getItems()).hasSize(1);
        // totals: selling 100 * 2 = 200; gst 12% -> 24 => final 224
        assertThat(saved.getTotalAmount()).isEqualTo(200.0);
        assertThat(saved.getGstTotal()).isEqualTo(24.0);
        assertThat(saved.getFinalAmount()).isEqualTo(224.0);

        // verify reduceStock called and payment recorded
        verify(productService, times(1)).reduceStock(1L, 2);
        verify(paymentService, times(1)).record(any(Payment.class));
        verify(billRepository, times(1)).save(any(Bill.class));
    }

    @Test
    void createBill_insufficientStock_throws() {
        Product p1 = sampleProduct(1L, 1, 100.0, 12.0);
        when(productService.get(1L)).thenReturn(p1);
        when(customerService.get(1L)).thenReturn(sampleCustomer(1L, "Ram"));

        CreateBillRequest req = new CreateBillRequest();
        req.setCustomerId(1L);
        CreateBillRequest.Item it = new CreateBillRequest.Item();
        it.setProductId(1L);
        it.setQty(2);
        req.setItems(List.of(it));

        assertThatThrownBy(() -> billingService.createBill(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Insufficient stock");

        verify(productService, times(1)).get(1L);
        verify(productService, never()).reduceStock(anyLong(), anyInt());
        verify(billRepository, never()).save(any(Bill.class));
        verify(paymentService, never()).record(any(Payment.class));
    }

    @Test
    void createBill_productNotFound_throws() {
        when(productService.get(1L)).thenThrow(new RuntimeException("Product not found: 1"));

        CreateBillRequest req = new CreateBillRequest();
        req.setCustomerId(1L);
        CreateBillRequest.Item it = new CreateBillRequest.Item();
        it.setProductId(1L);
        it.setQty(1);
        req.setItems(List.of(it));

        assertThatThrownBy(() -> billingService.createBill(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Product not found");

        verify(productService, times(1)).get(1L);
        verify(billRepository, never()).save(any(Bill.class));
    }
}
