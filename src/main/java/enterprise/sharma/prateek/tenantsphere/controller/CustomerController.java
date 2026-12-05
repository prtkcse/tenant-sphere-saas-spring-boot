package enterprise.sharma.prateek.tenantsphere.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

import org.springframework.http.HttpStatus;

import enterprise.sharma.prateek.tenantsphere.dto.CustomerRequest;
import enterprise.sharma.prateek.tenantsphere.dto.CustomerResponse;
import enterprise.sharma.prateek.tenantsphere.security.UserPrincipal;
import enterprise.sharma.prateek.tenantsphere.service.CustomerService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CustomerResponse create(@Valid @RequestBody CustomerRequest request,
			@AuthenticationPrincipal UserPrincipal principal) {

		return customerService.create(request, principal);
	}

	@GetMapping
	public List<CustomerResponse> findAll(@AuthenticationPrincipal UserPrincipal principal) {

		return customerService.findAll(principal);
	}

	@GetMapping("/{id}")
	public CustomerResponse findById(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {

		return customerService.findById(id, principal);
	}

	@PutMapping("/{id}")
	public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request,
			@AuthenticationPrincipal UserPrincipal principal) {

		return customerService.update(id, request, principal);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{id}")	
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {

		customerService.delete(id, principal);
	}

}
