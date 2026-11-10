# FUMIDEZ - Etapa 1 / Lote 2

## Objetivo
Consolidar los 10 procesos Spring Boot en un único ejecutable sin modificar reglas funcionales.

## Resultado
- Nuevo módulo ejecutable `FumidezApp`.
- Los paquetes de negocio originales se mantienen separados dentro de la misma JVM.
- Se eliminaron del ejecutable Spring Cloud Consul, OpenFeign, Ribbon, LoadBalancer y Stork.
- Los antiguos clientes Feign ahora son puertos Java implementados por adaptadores locales.
- `docker-compose.yml` levanta únicamente PostgreSQL + FumidezApp.
- El compose anterior queda como `docker-compose.legacy.yml` solo para referencia.
- El frontend debe usar `VITE_API_BASE_URL=http://localhost:8080` en desarrollo.

## Importante
Los módulos históricos permanecen en el repositorio como referencia/rollback, pero `settings.gradle.kts` solo incluye `FumidezApp`.

## Build local
```bash
./gradlew :FumidezApp:clean :FumidezApp:bootJar
```

## Ejecución local
Configurar variables desde `.env.example` y ejecutar la aplicación o usar Docker Compose.

## Pendiente para los siguientes lotes
- JWT / Spring Security y autorización.
- CORS global.
- Almacenamiento externo para fotos/facturas.
- Flyway y `ddl-auto=validate` en producción.
