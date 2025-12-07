package com.yourorg.agrobilling.service;

import com.yourorg.agrobilling.entity.Payment;
import com.yourorg.agrobilling.entity.Customer;
import com.yourorg.agrobilling.repository.PaymentRepository;
import com.yourorg.agrobilling.service.CustomerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository repo;
    private final CustomerService customerService;  // ADD FOR BALANCE LOGIC

    public PaymentService(PaymentRepository repo, CustomerService customerService) {
        this.repo = repo;
        this.customerService = customerService;  // ADD
    }

    public Payment record(Payment p) {
        // MOVED BALANCE LOGIC FROM CONTROLLER
        if (p.getCustomer() != null && p.getCustomer().getId() != null) {
            Customer customer = customerService.get(p.getCustomer().getId());
            // REDUCE outstanding balance by payment amount
            customerService.adjustOutstanding(customer.getId(), -p.getPaidAmount());
        }
        return repo.save(p);
    }

    public List<Payment> listAll() {
        return repo.findAll();
    }


    public List<Payment> listByCustomer(Long customerId) {
        return repo.findByCustomerId(customerId);
    }

    // ADD FOR GET /api/payments/{id}
    public Payment get(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + id));
    }
}
