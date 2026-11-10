# FUMIDEZ - Etapa 1 / Lote 3 - Seguridad

## Cambios
- El hash BCrypt dejó de utilizarse como token.
- El login devuelve un JWT firmado con expiración configurable.
- El hash de contraseña ya no forma parte de `UsuarioDto`.
- Los endpoints GET de usuarios devuelven DTOs sin contraseña.
- La edición de usuario conserva la contraseña existente si no se envía una nueva; si se cambia, se aplica BCrypt.
- Spring Security trabaja sin sesión de servidor (`STATELESS`).
- Todos los endpoints operativos requieren autenticación salvo login, recuperación de contraseña, health check y archivos heredados.
- CORS se centralizó en `SecurityConfig`; se eliminaron los `@CrossOrigin` dispersos.
- El frontend adjunta `Authorization: Bearer <JWT>` automáticamente.
- Las rutas de administración de usuarios del frontend ya requieren sesión.

## Variables
- `JWT_SECRET`: mínimo 32 caracteres. Debe ser secreto externo en producción.
- `JWT_EXPIRATION_MINUTES`: 480 por defecto.
- `CORS_ALLOWED_ORIGINS`: orígenes separados por coma.

## Roles
Los roles actuales `ADMIN` y `TECNICO` se incluyen en la identidad autenticada. La matriz detallada de autorización por módulo queda pendiente de validación funcional con FUMIDEZ para no alterar reglas de negocio sin aprobación.
