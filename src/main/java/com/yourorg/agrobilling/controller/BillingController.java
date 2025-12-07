package com.yourorg.agrobilling.controller;


import com.yourorg.agrobilling.entity.Bill;
import com.yourorg.agrobilling.service.BillingService;
import com.yourorg.agrobilling.dto.CreateBillRequest;
import com.yourorg.agrobilling.util.PdfGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;


@RestController
@RequestMapping("/api/bills")
public class BillingController {


    private final BillingService billingService;


    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @GetMapping("/abcd")
    public String abcd(){
        return "HII";
    }
    @PostMapping
    public ResponseEntity<?> createBill(@RequestBody CreateBillRequest req) {
        try {
            Bill b = billingService.createBill(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(b);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getBill(@PathVariable Long id) {
        Optional<Bill> b = billingService.findById(id);
        return b.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }


    @GetMapping(path = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public void getBillPdf(@PathVariable Long id, HttpServletResponse resp) throws Exception {
        Bill bill = billingService.findById(id).orElseThrow(() -> new RuntimeException("Bill not found"));
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "inline; filename=invoice-"+bill.getBillNo()+".pdf");
        PdfGenerator.generateInvoice(bill, resp.getOutputStream());
    }
}