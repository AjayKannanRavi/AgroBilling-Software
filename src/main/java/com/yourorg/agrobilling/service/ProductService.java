package com.yourorg.agrobilling.service;

import com.yourorg.agrobilling.entity.Product;
import com.yourorg.agrobilling.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repo;
    public ProductService(ProductRepository repo) { this.repo = repo; }

    public Product create(Product p) { return repo.save(p); }
    public List<Product> list() { return repo.findAll(); }
    public Product get(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found: " + id)); }
    public Product update(Long id, Product input) {
        Product ex = get(id);
        ex.setName(input.getName()); ex.setCategory(input.getCategory());
        ex.setBrand(input.getBrand()); ex.setBatchNo(input.getBatchNo());
        ex.setSellingPrice(input.getSellingPrice()); ex.setPurchasePrice(input.getPurchasePrice());
        ex.setGstPercent(input.getGstPercent()); ex.setStockQty(input.getStockQty());
        return repo.save(ex);
    }
    public void delete(Long id) { repo.deleteById(id); }

    public void reduceStock(Long productId, int qty) {
        Product p = get(productId);
        if (p.getStockQty() < qty) throw new RuntimeException("Insufficient stock for product: " + p.getName());
        p.setStockQty(p.getStockQty() - qty);
        repo.save(p);
    }

    public void increaseStock(Long productId, int qty) {
        Product p = get(productId);
        p.setStockQty(p.getStockQty() + qty);
        repo.save(p);
    }
}
