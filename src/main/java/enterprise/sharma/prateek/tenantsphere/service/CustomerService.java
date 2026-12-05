package enterprise.sharma.prateek.tenantsphere.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import enterprise.sharma.prateek.tenantsphere.dto.CustomerRequest;
import enterprise.sharma.prateek.tenantsphere.dto.CustomerResponse;
import enterprise.sharma.prateek.tenantsphere.entity.Customer;
import enterprise.sharma.prateek.tenantsphere.repository.CustomerRepository;
import enterprise.sharma.prateek.tenantsphere.repository.TenantRepository;
import enterprise.sharma.prateek.tenantsphere.security.UserPrincipal;

@Service
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final TenantRepository tenantRepository;

	public CustomerService(CustomerRepository customerRepository, TenantRepository tenantRepository) {

		this.customerRepository = customerRepository;
		this.tenantRepository = tenantRepository;
	}

	@Transactional
	public CustomerResponse create(CustomerRequest request, UserPrincipal principal) {

		Long tenantId = principal.getTenantId();

		if (customerRepository.existsByEmailAndTenantId(request.email(), tenantId)) {

			throw new IllegalArgumentException("Customer email already exists in this organization");
		}

		Customer customer = new Customer();

		customer.setName(request.name());
		customer.setEmail(request.email());
		customer.setPhone(request.phone());

		customer.setTenant(tenantRepository.getReferenceById(tenantId));

		return mapToResponse(customerRepository.save(customer));
	}

	@Transactional(readOnly = true)
	public List<CustomerResponse> findAll(UserPrincipal principal) {

		return customerRepository.findAllByTenantId(principal.getTenantId()).stream().map(this::mapToResponse).toList();
	}

	@Transactional(readOnly = true)
	public CustomerResponse findById(Long customerId, UserPrincipal principal) {

		Customer customer = getCustomer(customerId, principal.getTenantId());

		return mapToResponse(customer);
	}

	@Transactional
	public CustomerResponse update(Long customerId, CustomerRequest request, UserPrincipal principal) {

		Customer customer = getCustomer(customerId, principal.getTenantId());

		customer.setName(request.name());
		customer.setEmail(request.email());
		customer.setPhone(request.phone());

		return mapToResponse(customerRepository.save(customer));
	}

	@Transactional
	public void delete(Long customerId, UserPrincipal principal) {

		Customer customer = getCustomer(customerId, principal.getTenantId());

		customerRepository.delete(customer);
	}

	private Customer getCustomer(Long customerId, Long tenantId) {

		return customerRepository.findByIdAndTenantId(customerId, tenantId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
	}

	private CustomerResponse mapToResponse(Customer customer) {

		return new CustomerResponse(customer.getId(), customer.getName(), customer.getEmail(), customer.getPhone(),
				customer.getCreatedAt(), customer.getUpdatedAt());
	}

}
