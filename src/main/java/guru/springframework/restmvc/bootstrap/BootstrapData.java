package guru.springframework.restmvc.bootstrap;

import guru.springframework.restmvc.entities.Beer;
import guru.springframework.restmvc.entities.Customer;

import guru.springframework.restmvc.model.BeerStyle;
import java.math.BigDecimal;

import guru.springframework.restmvc.repositories.BeerRepository;
import guru.springframework.restmvc.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;
import guru.springframework.restmvc.services.BeerCsvService;
import guru.springframework.restmvc.model.BeerCSVRecord;
import java.io.File;
import java.util.List;
import java.io.FileNotFoundException;
import org.apache.commons.lang3.StringUtils;
import jakarta.transaction.Transactional;

@Component
@RequiredArgsConstructor
public class BootstrapData implements CommandLineRunner {
    
    private final BeerRepository beerRepository;
    private final CustomerRepository customerRepository;
    private final BeerCsvService beerCsvService;
    
    @Transactional
    @Override
    public void run(String... args) throws Exception {
        loadBeerData();
        loadCsvData();
        loadCustomerData();
        //System.out.println("Bootstrap Data NOT loaded");
    }

    private void loadBeerData() {
        Beer beer1 = Beer.builder()
            .beerName("Galaxy Cat")
            .beerStyle(BeerStyle.PALE_ALE)
            .upc("12356")
            .price(new BigDecimal("12.99"))
            .quantityOnHand(122)
            .build();

        beerRepository.save(beer1);

        Beer beer2 = Beer.builder()
            .beerName("Crank")
            .beerStyle(BeerStyle.PALE_ALE)
            .upc("12356222")
            .price(new BigDecimal("11.99"))
            .quantityOnHand(392)
            .build();
        beerRepository.save(beer2);

        Beer beer3 = Beer.builder()
            .beerName("Sunshine City")
            .beerStyle(BeerStyle.IPA)
            .upc("12356")
            .price(new BigDecimal("13.99"))
            .quantityOnHand(144)
            .build();
        beerRepository.save(beer3);
    }

    private void loadCustomerData() {
        Customer customer1 = Customer.builder()
            .customerName("John Doe")
            .build();
        customerRepository.save(customer1);
        Customer customer2 = Customer.builder()
            .customerName("Jane Smith")
            .build();
        customerRepository.save(customer2);
    }

    
    private void loadCsvData() throws FileNotFoundException {
        if (beerRepository.count() > 100) {
            return;
        }

        File file = ResourceUtils.getFile("classpath:csvdata/beers.csv");
        List<BeerCSVRecord> recs = beerCsvService.convertCSV(file);

        recs.forEach(beerCSVRecord -> {
            BeerStyle beerStyle = switch (beerCSVRecord.getStyle()) {
                case "American Pale Lager" -> BeerStyle.LAGER;
                case "American Pale Ale (APA)", "American Black Ale", "Belgian Dark Ale", "American Blonde Ale" ->
                        BeerStyle.ALE;
                case "American IPA", "American Double / Imperial IPA", "Belgian IPA" -> BeerStyle.IPA;
                case "American Porter" -> BeerStyle.PORTER;
                case "Oatmeal Stout", "American Stout" -> BeerStyle.STOUT;
                case "Saison / Farmhouse Ale" -> BeerStyle.SAISON;
                case "Fruit / Vegetable Beer", "Winter Warmer", "Berliner Weissbier" -> BeerStyle.WHEAT;
                case "English Pale Ale" -> BeerStyle.PALE_ALE;
                default -> BeerStyle.PILSNER;
            };

            beerRepository.save(Beer.builder()
                            .beerName(StringUtils.abbreviate(beerCSVRecord.getBeer(), 50))
                            .beerStyle(beerStyle)
                            .price(BigDecimal.TEN)
                            .upc(beerCSVRecord.getRow().toString())
                            .quantityOnHand(beerCSVRecord.getCount())
                    .build());
        });
    }


}
