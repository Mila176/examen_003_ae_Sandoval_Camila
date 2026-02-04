# Inventory Config Service

Microservicio en Kotlin con Spring Boot para administrar configuraciones internas de productos en inventario, con seguridad integrada con AWS Cognito.

---

## Cómo ejecutar el servicio

### Requisitos
- Java 21
- PostgreSQL instalado y corriendo
- Base de datos `inventory_db` creada
- AWS Cognito User Pool configurado

### Pasos para ejecutar

1. **Crear la base de datos en PostgreSQL:**
   ```sql
   CREATE DATABASE inventory_db;
   ```

2. **Ejecutar el servicio:**
   ```bash
   .\gradlew bootRun


El servicio estará disponible en `http://localhost:8080`

---

### Variables necesarias


 `DATABASE_URL` URL de conexión a PostgreSQL  `jdbc:postgresql://localhost:5432/inventory_db` 
 `DATABASE_USERNAME`  Usuario de PostgreSQL  `postgres` 
 `DATABASE_PASSWORD`  Contraseña de PostgreSQL  `admin` 
 `COGNITO_ISSUER_URI`  URI del issuer de Cognito 

### Configurar Cognito (issuer-uri)

El `issuer-uri` tiene el formato:
```
https://cognito-idp.{REGION}.amazonaws.com/{USER_POOL_ID}
```

**Ejemplo:**
```
https://cognito-idp.us-east-1.amazonaws.com/us-east-1_ABC123xyz
```

### Formas de configurar las variables

**Opción 1: En application.properties**
```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=https://cognito-idp.us-east-1.amazonaws.com/TU_USER_POOL_ID
```

**Opción 2: Variables de entorno del sistema**
```bash
export COGNITO_ISSUER_URI=https://cognito-idp.us-east-1.amazonaws.com/TU_USER_POOL_ID
export DATABASE_PASSWORD=tu_password
```

**Opción 3: Al ejecutar Gradle**
```bash
COGNITO_ISSUER_URI=https://cognito-idp.us-east-1.amazonaws.com/TU_USER_POOL_ID ./gradlew bootRun
```

---

## Cómo probar cada endpoint

### 1. Endpoint PÚBLICO (sin autenticación)

**GET /public/health** - Estado del servicio

```bash
curl http://localhost:8080/public/health
```

**Respuesta esperada:**
```json
{
  "status": "OK",
  "timestamp": "2026-02-04T10:30:00"
}
```

---

### 2. Endpoints AUTENTICADOS (requiere token válido, cualquier usuario)

Necesitas un token JWT de Cognito. Obtenerlo con AWS CLI:
```bash
aws cognito-idp initiate-auth \
  --auth-flow USER_PASSWORD_AUTH \
  --client-id TU_CLIENT_ID \
  --auth-parameters USERNAME=usuario@email.com,PASSWORD=tupassword
```

**GET /api/rules** - Lista todas las reglas

```bash
curl -H "Authorization: Bearer TU_TOKEN_JWT" \
  http://localhost:8080/api/rules
```

**GET /api/rules/{id}** - Obtiene una regla por ID

```bash
curl -H "Authorization: Bearer TU_TOKEN_JWT" \
  http://localhost:8080/api/rules/1
```

---

### 3. Endpoints ADMIN (requiere token con rol ADMIN)

El usuario debe pertenecer al grupo `ADMIN` en Cognito.

**POST /api/rules** - Crear nueva regla

```bash
curl -X POST http://localhost:8080/api/rules \
  -H "Authorization: Bearer TU_TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Max Stock Limit",
    "description": "Límite máximo de stock en bodega",
    "isActive": true
  }'
```

**PUT /api/rules/{id}** - Actualizar regla

```bash
curl -X PUT http://localhost:8080/api/rules/1 \
  -H "Authorization: Bearer TU_TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Max Stock Limit Updated",
    "description": "Descripción actualizada",
    "isActive": true
  }'
```

**PATCH /api/rules/{id}/toggle** - Activar/desactivar regla

```bash
curl -X PATCH http://localhost:8080/api/rules/1/toggle \
  -H "Authorization: Bearer TU_TOKEN_ADMIN"
```

**DELETE /api/rules/{id}** - Eliminar regla

```bash
curl -X DELETE http://localhost:8080/api/rules/1 \
  -H "Authorization: Bearer TU_TOKEN_ADMIN"
```

---

## Claims utilizados del JWT


 `sub` | `updatedBy` | ID único del usuario en Cognito. Se guarda en cada operación de creación/actualización para auditoría. 
 `cognito:groups` | Rol `ADMIN` | Lista de grupos del usuario. Si contiene "ADMIN", el usuario tiene permisos de administrador. 

### Ejemplo de JWT decodificado

```json
{
  "sub": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "cognito:groups": ["ADMIN"],
  "email": "admin@ejemplo.com",
  "iss": "https://cognito-idp.us-east-1.amazonaws.com/us-east-1_ABC123",
  ...
}
```

### Cómo se extraen los claims en el código

- **updatedBy**: Se extrae con `jwt.getClaimAsString("sub")` en el servicio
- **Rol ADMIN**: Se extrae con `jwt.getClaimAsStringList("cognito:groups")` en `SecurityConfig.kt`

---
