package com.yourorg.agrobilling.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourorg.agrobilling.entity.*;
import com.yourorg.agrobilling.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // disable security filters for tests
@ActiveProfiles("test")
public class BillingControllerIT {

    @Autowired MockMvc mvc;
    @Autowired ProductRepository productRepository;
    @Autowired CustomerRepository customerRepository;
    @Autowired BillRepository billRepository;
    @Autowired ObjectMapper mapper;

    @BeforeEach
    void setup() {
        billRepository.deleteAll();
        productRepository.deleteAll();
        customerRepository.deleteAll();

        Product p = new Product();
        p.setName("TestFert");
        p.setSellingPrice(100.0);
        p.setGstPercent(12.0);
        p.setStockQty(10);
        productRepository.save(p);

        Customer c = new Customer();
        c.setName("Ram");
        c.setPhone("9999999999");
        customerRepository.save(c);
    }

    @Test
    void createBill_api_and_get_pdf() throws Exception {
        var product = productRepository.findAll().get(0);
        var customer = customerRepository.findAll().get(0);

        var req = new java.util.HashMap<String,Object>();
        req.put("customerId", customer.getId());
        req.put("paymentMode", "CASH");
        req.put("paidAmount", 120.0);

        var item = new java.util.HashMap<String,Object>();
        item.put("productId", product.getId());
        item.put("qty", 1);
        req.put("items", List.of(item));

        String json = mapper.writeValueAsString(req);
        var resp = mvc.perform(post("/api/bills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        String body = resp.getResponse().getContentAsString();
        Bill bill = mapper.readValue(body, Bill.class);

        mvc.perform(get("/api/bills/" + bill.getId() + "/pdf"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));
    }
}
