package guru.springframework.restmvc.services;

import guru.springframework.restmvc.model.BeerDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import guru.springframework.restmvc.model.BeerStyle;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import guru.springframework.restmvc.repositories.BeerRepository;
import guru.springframework.restmvc.entities.Beer;
import guru.springframework.restmvc.mappers.BeerMapper;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

import java.util.concurrent.atomic.AtomicReference;
import org.springframework.util.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
@Primary
@RequiredArgsConstructor
public class BeerServiceJPA implements BeerService {
    private final BeerRepository beerRepository;
    private final BeerMapper beerMapper;

    private final static int DEFAULT_PAGE = 0;
    private final static int DEFAULT_PAGE_SIZE = 25;

    public PageRequest buildPageRequest(Integer pageNumber, Integer pageSize) {
        int queryPageNumber = pageNumber == null ? DEFAULT_PAGE : pageNumber-1;
        int queryPageSize = pageSize == null ? DEFAULT_PAGE_SIZE : pageSize;

        Sort sort = Sort.by(Sort.Order.asc("beerName"));

        return PageRequest.of(queryPageNumber, queryPageSize, sort);
    }

    @Override
    public Page<BeerDTO> listBeers(String beerName, BeerStyle beerStyle, Boolean showInventory, Integer pageNumber, Integer pageSize) {
        Page<Beer> beerPage;

        PageRequest pageRequest = buildPageRequest(pageNumber, pageSize);

        if (StringUtils.hasText(beerName) && beerStyle == null) {
            beerPage = listBeersByName(beerName, pageRequest);
        } else if (beerStyle != null && !StringUtils.hasText(beerName)) {
            beerPage = beerRepository.findAllByBeerStyle(beerStyle, pageRequest);
        } else if (beerStyle != null &&  StringUtils.hasText(beerName))  {
            beerPage = listBeersByNameAndStyle(beerName, beerStyle, pageRequest);
        } else {
            beerPage = beerRepository.findAll(pageRequest);
        }

        if ( showInventory != null && !showInventory) {
            beerPage.forEach(beer -> beer.setQuantityOnHand(null));
        }

        // return beerPage.stream()
        //     .map(beerMapper::beerToBeerDTO)
        //     .collect(Collectors.toList());

        return beerPage.map(beerMapper::beerToBeerDTO);
    }

    public Page<Beer> listBeersByNameAndStyle(String beerName, BeerStyle beerStyle, Pageable pageable) {
        return beerRepository.findAllByBeerNameIsLikeIgnoreCaseAndBeerStyle("%" + beerName + "%", beerStyle, pageable);
    }

    public Page<Beer> listBeersByName(String beerName, Pageable pageable) {
        return beerRepository.findAllByBeerNameIsLikeIgnoreCase("%" + beerName + "%", pageable);
    }

    @Override
    public Optional<BeerDTO> getBeerById(UUID id) {
        return Optional.ofNullable(
            beerMapper.beerToBeerDTO(
                beerRepository.findById(id).orElse(null)
            )
        );
    }

    @Override
    public BeerDTO saveNewBeer(BeerDTO beer) {
        return beerMapper.beerToBeerDTO(
            beerRepository.save(beerMapper.beerDTOToBeer(beer))
        );
    }

    @Override
    public Optional<BeerDTO> updateBeerById(UUID beerId, BeerDTO beer) {
        AtomicReference<Optional<BeerDTO>> atomicReference = new AtomicReference<>();
        beerRepository.findById(beerId).ifPresentOrElse(beerToSave -> {
            beerToSave.setBeerName(beer.getBeerName());
            beerToSave.setBeerStyle(beer.getBeerStyle());
            beerToSave.setUpc(beer.getUpc());
            beerToSave.setPrice(beer.getPrice());
            beerToSave.setQuantityOnHand(beer.getQuantityOnHand());
            atomicReference.set(Optional.of(beerMapper
                .beerToBeerDTO(beerRepository.save(beerToSave))));
        }, () -> {
            atomicReference.set(Optional.empty());
        });

        return atomicReference.get();
    }

    @Override
    public Boolean deleteBeerById(UUID beerId) {
        if (beerRepository.existsById(beerId)) {
            beerRepository.deleteById(beerId);
            return true;
        }
        return false;
    }

    @Override
    public Optional<BeerDTO> patchBeerById(UUID beerId, BeerDTO beer) {
        AtomicReference<Optional<BeerDTO>> atomicReference = new AtomicReference<>();
        beerRepository.findById(beerId).ifPresentOrElse(beerToPatch -> {
            if (StringUtils.hasText(beer.getBeerName())){
                beerToPatch.setBeerName(beer.getBeerName());
            }
            if (beer.getBeerStyle() != null){
                beerToPatch.setBeerStyle(beer.getBeerStyle());
            }
            if (StringUtils.hasText(beer.getUpc())){
                beerToPatch.setUpc(beer.getUpc());
            }
            if (beer.getPrice() != null){
                beerToPatch.setPrice(beer.getPrice());
            }
            if (beer.getQuantityOnHand() != null){
                beerToPatch.setQuantityOnHand(beer.getQuantityOnHand());
            }
            atomicReference.set(
                Optional.of(beerMapper
                    .beerToBeerDTO(beerRepository.save(beerToPatch))
                )
            );
        }, () -> {
            atomicReference.set(Optional.empty());
        });

        return atomicReference.get();
    }
}
