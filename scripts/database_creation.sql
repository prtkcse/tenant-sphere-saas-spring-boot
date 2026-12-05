CREATE DATABASE tenantsphere;

CREATE USER 'tenantsphere_user'@'localhost'
IDENTIFIED BY 'TenantSphere@2026';

GRANT ALL PRIVILEGES ON tenantsphere.*
TO 'tenantsphere_user'@'localhost';

FLUSH PRIVILEGES;