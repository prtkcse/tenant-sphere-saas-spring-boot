package enterprise.sharma.prateek.tenantsphere.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import enterprise.sharma.prateek.tenantsphere.entity.Tenant;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {

	boolean existsByNameIgnoreCase(String name);

}
