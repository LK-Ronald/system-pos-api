# System Post

System Post es el backend de un sistema de punto de venta (POS) para establecimientos comerciales. Su API REST permite registrar un administrador junto con su establecimiento, gestionar el catálogo por código de barras y registrar y consultar ventas.

Cada administrador accede al catálogo y a las ventas de su establecimiento. Al registrar una venta, el servidor toma los precios vigentes del catálogo, calcula los subtotales y el total, y guarda los precios unitarios aplicados en PostgreSQL.

## Puntos de entrada de la API

La URL base local es `http://localhost:8080`. Envía las solicitudes con cuerpo JSON usando `Content-Type: application/json`.

| Método | Ruta | Acceso | Resultado |
| --- | --- | --- | --- |
| GET | `/health` | Público | `200 OK` con `{"estado":"UP"}` si la API responde. |
| POST | `/api/auth/registro` | Público | `201 Created`. Crea el administrador y su establecimiento. Devuelve `cedula`, `correo` y `establecimientoId`. |
| POST | `/api/auth/login` | Público | `200 OK`. Recibe `correo` y `contrasena` y devuelve `token` y `tipo`. |
| POST | `/api/productos` | Bearer JWT | `201 Created`. Registra un producto con `codigoBarras`, `nombre`, `marca` y `precioVenta`. |
| GET | `/api/productos?codigoBarras={codigo}` | Bearer JWT | `200 OK`. Consulta un producto por código de barras. |
| PUT | `/api/productos?codigoBarras={codigo}` | Bearer JWT | `200 OK`. Actualiza `nombre`, `marca` y `precioVenta` del producto identificado por el código. |
| POST | `/api/ventas` | Bearer JWT | `201 Created`. Registra la venta y devuelve su detalle, con una cabecera `Location` que apunta a la venta. |
| GET | `/api/ventas` | Bearer JWT | `200 OK`. Devuelve el historial del establecimiento con `id`, `fecha` y `total` por venta. |
| GET | `/api/ventas/{id}` | Bearer JWT | `200 OK`. Devuelve la venta identificada por su UUID, con cantidades, precios unitarios y subtotales. |

### Flujo de uso

1. Registra al administrador enviando `cedula`, `correo`, `contrasena`, `nombreEstablecimiento` y un objeto `direccion` con `calle`, `manzana` y `lote`.
2. Inicia sesión y utiliza el valor de `token` en la cabecera `Authorization: Bearer <token>` de cada solicitud protegida.
3. Registra un producto en el catálogo. El código de barras es único dentro de cada establecimiento.
4. Registra la venta enviando al menos una línea con el código del producto y una cantidad mayor que cero.

```json
{
  "lineas": [
    {
      "codigoBarras": "7701234567890",
      "cantidad": 2.5
    }
  ]
}
```

Las cantidades y los precios admiten hasta un decimal. El servidor redondea cada subtotal hacia arriba a un decimal y suma los subtotales para obtener el total de la venta.

Con la aplicación en ejecución, puedes explorar los esquemas y enviar solicitudes desde [Swagger UI](http://localhost:8080/swagger-ui/index.html). El contrato JSON está disponible en [OpenAPI](http://localhost:8080/v3/api-docs).

## Arranque local

Necesitas JDK 21 y una instancia de PostgreSQL en ejecución. Los comandos siguientes se ejecutan desde la raíz del proyecto en PowerShell.

Crea una base vacía si todavía no existe. El comando requiere que el cliente de PostgreSQL esté disponible en el PATH.

```powershell
createdb -h localhost -p 5432 -U postgres system_post
```

Configura la conexión y genera una clave JWT para el entorno local. Usa `DB_INIT_MODE=always` en el primer arranque sobre la base vacía para aplicar [el esquema SQL](src/main/resources/database_postgres.sql).

```powershell
$env:DB_PASSWORD = 'tu-contrasena-local'
$jwtKey = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($jwtKey)
$rng.Dispose()
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($jwtKey)
$env:DB_INIT_MODE = 'always'
.\mvnw.cmd spring-boot:run
```

Para los siguientes arranques, configura `$env:DB_INIT_MODE = 'never'` antes de ejecutar Maven. Conserva la misma clave JWT entre reinicios si necesitas que los tokens vigentes sigan siendo válidos.

```powershell
curl.exe http://localhost:8080/health
```

### Variables de entorno

| Variable | Valor predeterminado o requisito |
| --- | --- |
| `DB_HOST` | `localhost` |
| `DB_PORT` | `5432` |
| `DB_NAME` | `system_post` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | Vacía por defecto. Configura la contraseña de tu usuario de PostgreSQL. |
| `DB_SSLMODE` | `prefer` |
| `DB_INIT_MODE` | `never`. Usa `always` para aplicar el esquema en una base vacía. |
| `JWT_SECRET_BASE64` | Obligatoria. Clave en Base64 de al menos 32 bytes aleatorios. |
| `JWT_TTL_MINUTES` | `30` minutos. |
| `SWAGGER_ENABLED` | `true`. Controla Swagger UI y OpenAPI. |

## Arquitectura y pruebas

El proyecto usa Java 21, Spring Boot, Spring Security con JWT y PostgreSQL mediante JDBC. El código sigue una arquitectura hexagonal bajo el paquete `com.system.pos`.

| Capa | Responsabilidad |
| --- | --- |
| `domain` | Modelos, objetos de valor y reglas de negocio. |
| `application` | Casos de uso y puertos para autenticación, catálogo y ventas. |
| `infrastructure` | Controladores REST, adaptadores JDBC, seguridad y configuración. |

Ejecuta las pruebas con Maven Wrapper.

```powershell
.\mvnw.cmd test
```

Las pruebas de integración con PostgreSQL se habilitan al definir `POS_TEST_DB_URL` con la URL JDBC de una base de pruebas. Configura también `POS_TEST_DB_USERNAME` y `POS_TEST_DB_PASSWORD` según la conexión. El usuario debe poder crear esquemas temporales para las pruebas.
