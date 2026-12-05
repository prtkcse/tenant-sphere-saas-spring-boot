package enterprise.sharma.prateek.tenantsphere.dto;

import java.time.LocalDateTime;

public record CustomerResponse(

		Long id, String name, String email, String phone, LocalDateTime createdAt, LocalDateTime updatedAt

) {}
