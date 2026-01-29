package guru.springframework.restmvc.repositories;

import java.util.UUID;
import guru.springframework.restmvc.entities.Beer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import guru.springframework.restmvc.model.BeerStyle;

public interface BeerRepository extends JpaRepository<Beer, UUID> {
    List<Beer> findAllByBeerNameIsLikeIgnoreCase(String beerName);
    List<Beer> findAllByBeerStyle(BeerStyle beerStyle);
}
