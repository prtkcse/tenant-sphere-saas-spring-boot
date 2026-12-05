package enterprise.sharma.prateek.tenantsphere.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;

	public JwtAuthenticationFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String header = request.getHeader("Authorization");
		if (header != null && header.startsWith("Bearer ")) {

			String token = header.substring(7);

			try {
				Claims claims = jwtService.extractClaims(token);

				Long userId = claims.get("userId", Number.class).longValue();
				Long tenantId = claims.get("tenantId", Number.class).longValue();

				String email = claims.getSubject();
				String name = claims.get("name", String.class);
				String role = claims.get("role", String.class);

				if (userId <= 0 || tenantId <= 0 || email == null || name == null
						|| !("ADMIN".equals(role) || "MEMBER".equals(role))) {
					response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid authentication token");
					return;
				}

				UserPrincipal principal = new UserPrincipal(userId, tenantId, email, "", name, role);

				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(principal,
						null, principal.getAuthorities());

				SecurityContextHolder.getContext().setAuthentication(authentication);

			} catch (JwtException | IllegalArgumentException ex) {

				SecurityContextHolder.clearContext();

				response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT token");

				return;
			}
		}

		filterChain.doFilter(request, response);

	}

}
