package al.bruno.tig.repository;

import al.bruno.tig.entity.Home;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HomeRepository extends JpaRepository<Home, Long> {
    Home findHomeByVersion(int version);
}
