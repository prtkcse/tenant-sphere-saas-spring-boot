package enterprise.sharma.prateek.tenantsphere.dto;

public record AuthResponse(

		String token, String tokenType, Long tenantId, String organizationName, String userName, String role

) {}
