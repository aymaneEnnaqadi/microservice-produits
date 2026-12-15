package com.mproduits.controller;

import com.mproduits.configurations.ApplicationPropertiesConfiguration;
import com.mproduits.model.Product;
import com.mproduits.service.IServiceProduct;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import com.mproduits.exceptions.ProductNotFoundException;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final IServiceProduct serviceProduct;
    private final ApplicationPropertiesConfiguration appProperties;

    @GetMapping("/Produits")
    public List<Product> listeDesProduits() {

        List<Product> products = serviceProduct.findAll();

        return products.stream()
                .limit(appProperties.getLimitDeProduits())
                .toList();
    }

    @GetMapping("/Produits/{id}")
    public Product afficherUnProduit(@PathVariable Integer id) {

        return serviceProduct.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Produit introuvable avec id : " + id
                        )
                );
    }
}