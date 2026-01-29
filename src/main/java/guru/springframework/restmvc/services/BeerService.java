package guru.springframework.restmvc.services;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

import guru.springframework.restmvc.model.BeerDTO;
import guru.springframework.restmvc.model.BeerStyle;

public interface BeerService {
    List<BeerDTO> listBeers(String beerName, BeerStyle beerStyle);
    Optional<BeerDTO> getBeerById(UUID id);
    BeerDTO saveNewBeer(BeerDTO beer);
    Optional<BeerDTO> updateBeerById(UUID beerId, BeerDTO beer);
    Boolean deleteBeerById(UUID beerId);
    Optional<BeerDTO> patchBeerById(UUID beerId, BeerDTO beer);
}
