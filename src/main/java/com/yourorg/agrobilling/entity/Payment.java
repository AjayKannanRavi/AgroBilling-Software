package com.yourorg.agrobilling.entity;


import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "bill_id")
    private Bill bill;


    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;


    private Double paidAmount;
    private LocalDateTime paidDate = LocalDateTime.now();
    private String mode;


    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Bill getBill() { return bill; }
    public void setBill(Bill bill) { this.bill = bill; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(Double paidAmount) { this.paidAmount = paidAmount; }
    public LocalDateTime getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDateTime paidDate) { this.paidDate = paidDate; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
}