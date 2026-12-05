package enterprise.sharma.prateek.tenantsphere.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import enterprise.sharma.prateek.tenantsphere.dto.AuthResponse;
import enterprise.sharma.prateek.tenantsphere.dto.LoginRequest;
import enterprise.sharma.prateek.tenantsphere.dto.RegisterRequest;
import enterprise.sharma.prateek.tenantsphere.entity.AppUser;
import enterprise.sharma.prateek.tenantsphere.entity.Tenant;
import enterprise.sharma.prateek.tenantsphere.enums.Role;
import enterprise.sharma.prateek.tenantsphere.repository.TenantRepository;
import enterprise.sharma.prateek.tenantsphere.repository.UserRepository;
import enterprise.sharma.prateek.tenantsphere.security.JwtService;
import enterprise.sharma.prateek.tenantsphere.security.UserPrincipal;


@Service
public class AuthService {

	private final TenantRepository tenantRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(TenantRepository tenantRepository, UserRepository userRepository,
			PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {

		this.tenantRepository = tenantRepository;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {

		if (tenantRepository.existsByNameIgnoreCase(request.organizationName())) {

			throw new IllegalArgumentException("Organization name already exists");
		}

		if (userRepository.existsByEmail(request.email())) {

			throw new IllegalArgumentException("Email is already registered");
		}

		Tenant tenant = new Tenant();
		tenant.setName(request.organizationName());

		tenant = tenantRepository.save(tenant);

		AppUser user = new AppUser();

		user.setName(request.adminName());
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setRole(Role.ADMIN);
		user.setTenant(tenant);

		userRepository.save(user);

		UserPrincipal principal = new UserPrincipal(user.getId(), tenant.getId(), user.getEmail(), user.getPassword(),
				user.getName(), user.getRole().name());

		String token = jwtService.generateToken(principal);

		return new AuthResponse(token, "Bearer", tenant.getId(), tenant.getName(), user.getName(),
				user.getRole().name());
	}

	public AuthResponse login(LoginRequest request) {

		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));

		UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

		String token = jwtService.generateToken(principal);

		var user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		return new AuthResponse(token, "Bearer", principal.getTenantId(), user.getTenant().getName(),
				principal.getName(), principal.getRole());
	}

}
