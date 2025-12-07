package com.yourorg.agrobilling.service;

import com.yourorg.agrobilling.entity.Customer;
import com.yourorg.agrobilling.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository repo;
    public CustomerService(CustomerRepository repo) { this.repo = repo; }

    public Customer create(Customer c) { return repo.save(c); }
    public List<Customer> list() { return repo.findAll(); }
    public Customer get(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Customer not found: " + id)); }
    public Customer update(Long id, Customer input) {
        Customer e = get(id);
        e.setName(input.getName()); e.setPhone(input.getPhone());
        e.setAddress(input.getAddress()); e.setAadhaar(input.getAadhaar());
        return repo.save(e);
    }
    public void delete(Long id) { repo.deleteById(id); }

    public void adjustOutstanding(Long customerId, double delta) {
        Customer c = get(customerId);
        double old = c.getOutstandingBalance() == null ? 0.0 : c.getOutstandingBalance();
        c.setOutstandingBalance(old + delta);
        repo.save(c);
    }
}
