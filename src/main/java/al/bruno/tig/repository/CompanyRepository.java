package al.bruno.tig.repository;


import al.bruno.tig.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Project, Long> {

}
