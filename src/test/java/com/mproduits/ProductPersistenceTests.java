package com.mproduits;

import com.mproduits.model.Product;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ProductPersistenceTests {
    @Test
    @Transactional
    void savesAndLoadsProduct(@Autowired EntityManager entityManager) {
        Product product = new Product(0, "Clavier", "USB", "clavier.png", 120.0);
        entityManager.persist(product);
        entityManager.flush();
        entityManager.clear();

        assertThat(product.getId()).isPositive();
        Product loaded = entityManager.find(Product.class, product.getId());
        assertThat(loaded).usingRecursiveComparison().isEqualTo(product);
    }
}
