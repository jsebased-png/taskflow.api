# taskflow.api

## Probar la API

[Abrir Swagger UI](https://taskflow-api-k37o.onrender.com/swagger-ui/index.html#)
[Taskflow_render](https://taskflow-api-k37o.onrender.com)
Usuarios de prueba registrados:

- Admin: admin | admin@taskflow.com | admin123
- Carlos Dev: carlos.dev | carlos@taskflow.com | TaskFlow2026!
- Laura QA: laura.qa | laura@taskflow.com | SecurePass2026*
- Andres Ops: andres.ops | andres@taskflow.com | CloudTest2026#

## Despliegue en Render

Render puede construir el servicio desde el `Dockerfile` de la raíz. Usa una imagen de compilación Maven con Java 17 y una imagen de ejecución JRE 17, coherentes con `pom.xml`. Configura el health check del Web Service como `/api/v1/health`; este endpoint ya es público en `SecurityConfig`. No se usa Actuator.

La aplicación usa la base de datos MySQL de Layerbase indicada en la conexión directa. Configura estas variables en **Render → Environment**:

| Variable | Valor |
| --- | --- |
| `JWT_SECRET` | Secreto Base64 aleatorio de al menos 32 bytes. Genera uno con `openssl rand -base64 32`; no reutilices el valor de desarrollo. |
| `DB_URL` | `jdbc:mysql://cedar.cloud.layerbase.dev:31198/taskflow_db?sslMode=REQUIRED&serverTimezone=UTC` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | Contraseña de la base MySQL. |
| `CORS_ALLOWED_ORIGINS` | Orígenes exactos del frontend, separados por comas y sin `/` final, por ejemplo `https://app.example.com`. |
| `PORT` | Render la proporciona automáticamente; no hace falta definirla manualmente. Localmente, la aplicación usa `8080` si no está definida. |

No guardes credenciales ni secretos en el repositorio. `DB_URL` y `DB_USER` tienen los valores de conexión indicados arriba y se pueden sobrescribir con variables de entorno. Configura `DB_PASSWORD` y `JWT_SECRET` como secretos en Render. El password mostrado en la captura debe rotarse antes del despliegue.

### Comprobar antes de subir cambios

En PowerShell, compila el artefacto y la imagen Docker:

```powershell
.\mvnw.cmd clean package -DskipTests
docker build -t taskflow-api .
```

Para ejecutar la aplicación localmente, define las variables necesarias (con una instancia MySQL local disponible) y comprueba el endpoint de salud:

```powershell
$env:PORT = "8080"
$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:DB_URL = "jdbc:mysql://localhost:3306/taskflowdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USER = "root"
$env:DB_PASSWORD = "<contraseña-local>"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:3000,http://localhost:5173"
.\mvnw.cmd spring-boot:run
```

En otra terminal:

```powershell
Invoke-RestMethod http://localhost:8080/api/v1/health
```
