package com.mproduits.service;

import com.mproduits.dao.ProductDao;
import com.mproduits.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.boot.CommandLineRunner;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ServiceProduct implements IServiceProduct, CommandLineRunner {


    private final ProductDao productDao;

    @Override
    public Optional<Product> findById(Integer id) {
        return productDao.findById(id);
    }

    @Override
    public List<Product> findAll() {
        return productDao.findAll();
    }

    @Override
    public void save(Product product) {
        productDao.save(product);
    }

    @Override
    public void deleteById(Integer id) {
        productDao.deleteById(id);
    }

    @Override
    public Product update(Product product) {
        return productDao.save(product);
    }

    @Override
    public void run(String... args) throws Exception {

        productDao.save(new Product(0, "Laptop", "Dell", "laptop.jpg", 8500.0));
        productDao.save(new Product(0, "Mouse", "Logitech", "mouse.jpg", 150.0));
        productDao.save(new Product(0, "Keyboard", "HP", "keyboard.jpg", 300.0));
        productDao.save(new Product(0, "Monitor", "Samsung", "monitor.jpg", 2200.0));
        productDao.save(new Product(0, "Phone", "iPhone", "phone.jpg", 9000.0));
        productDao.save(new Product(0, "Tablet", "Lenovo", "tablet.jpg", 3500.0));

    }
}