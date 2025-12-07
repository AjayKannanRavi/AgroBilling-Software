package com.yourorg.agrobilling.repository;


import com.yourorg.agrobilling.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;


public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByBillNo(String billNo);
}