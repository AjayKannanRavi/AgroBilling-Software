package com.yourorg.agrobilling.service;

import com.yourorg.agrobilling.dto.CreateBillRequest;
import com.yourorg.agrobilling.entity.*;
import com.yourorg.agrobilling.repository.BillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.yourorg.agrobilling.dto.CreateBillRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BillingService {

    private final BillRepository billRepository;
    private final ProductService productService;
    private final CustomerService customerService;
    private final PaymentService paymentService;

    public BillingService(BillRepository billRepository, ProductService productService,
                          CustomerService customerService, PaymentService paymentService) {
        this.billRepository = billRepository;
        this.productService = productService;
        this.customerService = customerService;
        this.paymentService = paymentService;
    }

    @Transactional
    public Bill createBill(CreateBillRequest req) {
        if (req == null || req.getItems() == null || req.getItems().isEmpty()) {
            throw new IllegalArgumentException("Bill items required");
        }

        Customer customer;
        if (req.getCustomerId() != null) {
            customer = customerService.get(req.getCustomerId());
        } else {
            Customer newC = new Customer();
            newC.setName(req.getCustomerName());
            newC.setPhone(req.getCustomerPhone());
            newC.setAddress(req.getCustomerAddress());
            customer = customerService.create(newC);
        }

        Bill bill = new Bill();
        bill.setBillNo(generateBillNo());
        bill.setCustomer(customer);
        bill.setPaymentMode(req.getPaymentMode());
        bill.setShopName(req.getShopName());
        bill.setShopAddress(req.getShopAddress());
        bill.setShopGst(req.getShopGst());

        double total = 0.0;
        double gstTotal = 0.0;
        List<BillItem> items = new ArrayList<>();

        for (CreateBillRequest.Item i : req.getItems()) {
            Product p = productService.get(i.getProductId());
            if (p.getStockQty() < i.getQty()) throw new RuntimeException("Insufficient stock for " + p.getName());

            double linePrice = p.getSellingPrice() * i.getQty();
            double gstAmt = linePrice * (p.getGstPercent() / 100.0);

            BillItem bi = new BillItem();
            bi.setBill(bill);
            bi.setProduct(p);
            bi.setQty(i.getQty());
            bi.setPrice(p.getSellingPrice());
            bi.setGstPercent(p.getGstPercent());
            bi.setLineTotal(linePrice + gstAmt);
            items.add(bi);

            total += linePrice;
            gstTotal += gstAmt;

            productService.reduceStock(p.getId(), i.getQty());
        }

        bill.setItems(items);
        bill.setTotalAmount(total);
        bill.setGstTotal(gstTotal);
        bill.setFinalAmount(total + gstTotal);

        Bill saved = billRepository.save(bill);

        if (req.getPaidAmount() != null && req.getPaidAmount() > 0) {
            Payment payment = new Payment();
            payment.setBill(saved);
            payment.setCustomer(customer);
            payment.setPaidAmount(req.getPaidAmount());
            payment.setMode(req.getPaymentMode());
            paymentService.record(payment);
        }


        return saved;
    }

    public Optional<Bill> findById(Long id) {
        return billRepository.findById(id);
    }

    private String generateBillNo() {
        return "BILL-" + UUID.randomUUID().toString().substring(0,8).toUpperCase();
    }

    // CreateBillRequest nested class (same as you had)...
}
