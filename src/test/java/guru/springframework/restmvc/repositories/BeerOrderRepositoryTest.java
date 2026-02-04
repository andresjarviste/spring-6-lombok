package guru.springframework.restmvc.repositories;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;

import guru.springframework.restmvc.entities.Beer;
import guru.springframework.restmvc.entities.BeerOrder;
import guru.springframework.restmvc.entities.BeerOrderShipment;
import guru.springframework.restmvc.entities.Customer;
import jakarta.transaction.Transactional;

@SpringBootTest
public class BeerOrderRepositoryTest {

    @Autowired
    BeerOrderRepository beerOrderRepository;

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    BeerRepository beerRepository;

    Customer testCustomer;
    Beer testBeer;

    @BeforeEach
    void setUp() {
        testCustomer = customerRepository.findAll().get(0);
        testBeer = beerRepository.findAll().get(0);
    }

    @Transactional
    @Test
    void testBeerOrders() {
        BeerOrder beerOrder = BeerOrder.builder()
            .customerRef("Test order")
            .customer(testCustomer)
            .beerOrderShipment(BeerOrderShipment.builder()
                .trackingNumber("1234567890")
                .build())
            .build();
        BeerOrder savedBeerOrder = beerOrderRepository.save(beerOrder);

        System.out.println(savedBeerOrder.getCustomerRef());
    }
    
}
