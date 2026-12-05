package enterprise.sharma.prateek.tenantsphere.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import enterprise.sharma.prateek.tenantsphere.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

	List<Customer> findAllByTenantId(Long tenantId);

	Optional<Customer> findByIdAndTenantId(Long customerId, Long tenantId);

	boolean existsByEmailAndTenantId(String email, Long tenantId);

}
