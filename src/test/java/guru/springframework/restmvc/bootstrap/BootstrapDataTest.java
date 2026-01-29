package guru.springframework.restmvc.bootstrap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import guru.springframework.restmvc.repositories.BeerRepository;
import guru.springframework.restmvc.repositories.CustomerRepository;
import guru.springframework.restmvc.services.BeerCsvService;
import guru.springframework.restmvc.services.BeerCsvServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

@DataJpaTest
@Import(BeerCsvServiceImpl.class)
class BootstrapDataTest {
    @Autowired
    BeerRepository beerRepository;

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    BeerCsvService beerCsvService;

    @Test
    void testLoadBootstrapData() throws Exception {
        BootstrapData bootstrapData = new BootstrapData(beerRepository, customerRepository, beerCsvService);
        bootstrapData.run();
        assertThat(beerRepository.count()).isEqualTo(2413);
        assertThat(customerRepository.count()).isEqualTo(2);
    }

}