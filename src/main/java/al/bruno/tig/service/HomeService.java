package al.bruno.tig.service;

import al.bruno.tig.domain.Home;
import al.bruno.tig.repository.HomeRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class HomeService {
    private final HomeRepository homeRepository;

    public HomeService(HomeRepository homeRepository) {
        this.homeRepository = homeRepository;
    }

    public Optional<Home> findHome() {
        return homeRepository.findFirstByOrderByIdAsc()
                .map(home -> new Home(
                        home.getTitle(),
                        home.getDescription(),
                        home.getHero()
                ));
    }
}
