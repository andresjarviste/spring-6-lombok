package guru.springframework.restmvc.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;

import guru.springframework.restmvc.entities.Beer;
import guru.springframework.restmvc.entities.Category;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import guru.springframework.restmvc.bootstrap.BootstrapData;
import guru.springframework.restmvc.services.BeerCsvServiceImpl;

@DataJpaTest
@Import({BootstrapData.class, BeerCsvServiceImpl.class})
public class CategoryRepositoryTest {
    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    BeerRepository beerRepository;

    Beer testBeer;

    @BeforeEach
    void setUp() {
        testBeer = beerRepository.findAll().get(0);
    }

    @Transactional
    @Test
    void testAddCategory() {
        Category savedCategory = categoryRepository.save(
            Category.builder()
                .description("Test Category")
                .build());

        testBeer.addCategory(savedCategory);
        Beer savedBeer = beerRepository.save(testBeer);

        System.out.println(savedBeer.getBeerName());
    }
}
