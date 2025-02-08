package al.bruno.tig.service;

import al.bruno.tig.domain.Home;
import al.bruno.tig.repository.HomeRepository;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.hilla.BrowserCallable;

@AnonymousAllowed
@BrowserCallable
public class HomeService {
    private final HomeRepository homeRepository;
    public HomeService(HomeRepository homeRepository) {
        this.homeRepository = homeRepository;
    }
    public Home findHomeByVersion(int version) {
        var home = homeRepository.findHomeByVersion(version);
        return new Home(
                home.getTitle(),
                home.getDescription(),
                home.getHero()
        );
    }
}
