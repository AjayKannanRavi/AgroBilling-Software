package com.yourorg.agrobilling.controller;

import com.yourorg.agrobilling.entity.Payment;
import com.yourorg.agrobilling.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // CREATE PAYMENT
    @PostMapping
    public ResponseEntity<Payment> create(@RequestBody Payment p) {
        Payment saved = paymentService.record(p);
        return ResponseEntity
                .created(URI.create("/api/payments/" + saved.getId()))
                .body(saved);
    }

    // LIST ALL (optional)
    @GetMapping
    public List<Payment> list() {
        return paymentService.listAll();
    }

    // LIST BY CUSTOMER – this is what React calls
//    @GetMapping("/customer/{customerId}")
//    public List<Payment> forCustomer(@PathVariable Long customerId) {
//        return paymentService.listByCustomer(customerId);
//    }

    @GetMapping("/customer/{customerId}")
    public List<Payment> forCustomer(@PathVariable Long customerId) {
        System.out.println(">>> HIT PaymentController /api/payments/customer/" + customerId);
        return paymentService.listByCustomer(customerId);
    }

    // GET ONE PAYMENT
    @GetMapping("/{id}")
    public ResponseEntity<Payment> get(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(paymentService.get(id));
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
