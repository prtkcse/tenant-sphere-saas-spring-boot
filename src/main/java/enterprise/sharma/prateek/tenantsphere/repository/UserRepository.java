package enterprise.sharma.prateek.tenantsphere.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import enterprise.sharma.prateek.tenantsphere.entity.AppUser;

public interface UserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByEmail(String email);

	boolean existsByEmail(String email);

}
