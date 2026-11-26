# TEMA 7: Autenticación con JWT y Roles (RBAC) en Spring Boot

**Categoría:** Seguridad  
**Tecnología:** Spring Boot 3 + Spring Security 6 + JWT (jjwt) + MySQL / JPA  
**Modalidad:** Exposición: El grupo enseña a sus compañeros a construir y proteger la API (Aprender Enseñando)  

---

## 🎯 Objetivo de la Exposición

> **"Ponerle llave a la API":** Agregar un sistema de inicio de sesión que valide credenciales, emita un token digital firmado (**JWT**) y proteja las rutas y operaciones según el rol del usuario (**ADMIN** vs **USER**).

---

## 📚 1. Respuestas de Investigación (Preguntas Clave para Exponer)

### 1.1 ¿Qué es la Autenticación y qué es la Autorización? (No son lo mismo)
* **Autenticación (¿Quién eres?):** Es el proceso de **verificar la identidad** de un usuario o cliente. Ocurre cuando el usuario envía su correo y contraseña (o huella, 2FA) y el servidor valida que realmente es quien dice ser. Si las credenciales coinciden, el usuario queda autenticado.
* **Autorización (¿Qué tienes permiso de hacer?):** Es el proceso de **verificar los privilegios y permisos** de una identidad ya autenticada. Determina si ese usuario tiene acceso a un recurso específico o acción (por ejemplo, si un usuario regular puede borrar productos o si solo el administrador puede hacerlo).

> **Analogía para la clase:** La tarjeta de identidad o cédula es tu **autenticación** (demuestra quién eres). El boleto VIP o la llave de la sala de servidores es tu **autorización** (te permite entrar a un lugar reservado).

---

### 1.2 ¿Qué es un Token JWT y de qué partes se compone?
Un **JWT (JSON Web Token)** es un estándar abierto (RFC 7519) que define una forma compacta y autónoma (*self-contained*) para transmitir información segura entre partes en formato JSON. Se utiliza en arquitecturas **Stateless** (sin estado en servidor).

Un JWT tiene tres partes separadas por puntos (`.`):
$$\text{token} = \text{Header} \ .\  \text{Payload} \ .\  \text{Signature}$$

1. **Header (Encabezado):** Especifica el tipo de token (`JWT`) y el algoritmo de firma criptográfica utilizado (por ejemplo, `HS256` o `RS256`).
   ```json
   {
     "alg": "HS256",
     "typ": "JWT"
   }
   ```
2. **Payload (Cuerpo / Claims):** Contiene los datos o declaraciones (*claims*), como el identificador del usuario (`sub`), el rol (`rol: ADMIN`), fecha de emisión (`iat`) y fecha de caducidad (`exp`).
   ```json
   {
     "sub": "admin@sena.com",
     "rol": "ADMIN",
     "nombre": "Administrador Sena",
     "iat": 1728320000,
     "exp": 1728406400
   }
   ```
3. **Signature (Firma Digital):** Se genera combinando el Header en Base64Url, el Payload en Base64Url y una **clave secreta privada** del servidor, pasándolos por el algoritmo de hashing (HMAC SHA-256):
   $$\text{HMACSHA256}(\text{base64UrlEncode}(\text{Header}) + "." + \text{base64UrlEncode}(\text{Payload}),\ \text{claveSecreta})$$
   * **¿Por qué es seguro?** Si un atacante altera el Payload (por ejemplo, cambia `"rol": "USER"` a `"ADMIN"`), la firma ya no coincidirá y el servidor rechazará inmediatamente la petición.

---

### 1.3 ¿Qué es RBAC (Control de Acceso Basado en Roles)?
**RBAC (*Role-Based Access Control*)** es un modelo de seguridad donde los permisos de acceso al sistema se asignan a **roles** específicos, y luego los usuarios se asignan a uno o más de esos roles:
* **ADMIN:** Acceso total (crear productos, actualizar, eliminar, consultar).
* **USER (Usuario regular):** Solo lectura o consulta de productos (`GET /apiproductos/list`). No puede alterar inventario.
* **Sin rol / Anónimo:** Acceso únicamente al login y catálogo público.

---

### 1.4 ¿Por qué es una pésima idea guardar contraseñas en texto plano? (Hashing con BCrypt)
* **Peligro:** Si la base de datos sufre una filtración (SQL Injection, robo de respaldos, acceso no autorizado), las contraseñas de todos los usuarios quedarían expuestas de inmediato, comprometiendo además otras cuentas de las víctimas.
* **La Solución (Hashing Criptográfico):** Las funciones hash son **unidireccionales** ($y = \text{hash}(x)$, pero es matemáticamente inviable calcular $x$ a partir de $y$).
* **BCrypt:** Es un algoritmo diseñado específicamente para contraseñas. Incorpora:
  * **Salt (Sal aleatoria):** Una cadena aleatoria que se concatena antes de hashear para evitar ataques de diccionario y *Rainbow Tables*.
  * **Work Factor (Costo computacional graduable):** Se puede ralentizar a propósito el cálculo para hacer inviables los ataques de fuerza bruta.

---

## 🔄 2. Diagrama del Flujo de Autenticación y Autorización

```mermaid
sequenceDiagram
    autonumber
    actor Cliente as Cliente (Postman / Frontend)
    participant Filtro as JwtAuthenticationFilter
    participant Security as Spring Security (SecurityFilterChain)
    participant AuthMgr as AuthenticationManager & DB
    participant API as API Controller (/apiproductos)

    Note over Cliente, AuthMgr: PASO 1: Inicio de Sesión (Login)
    Cliente->>AuthMgr: POST /api/auth/login (email + password)
    AuthMgr->>AuthMgr: Valida con BCrypt contra la BD
    AuthMgr-->>Cliente: Retorna JWT Token (con rol y expiración)

    Note over Cliente, API: PASO 2: Petición SIN Token a ruta protegida
    Cliente->>Filtro: POST /apiproductos/create (Sin cabecera Authorization)
    Filtro->>Security: Pasa sin usuario autenticado
    Security-->>Cliente: 401 Unauthorized (Acceso Denegado: Token ausente)

    Note over Cliente, API: PASO 3: Petición con Token USER a ruta ADMIN
    Cliente->>Filtro: POST /apiproductos/create + Header Authorization: Bearer <token_user>
    Filtro->>Security: Valida firma y establece rol ROLE_USER
    Security-->>Cliente: 403 Forbidden (Permisos insuficientes: Requiere rol ADMIN)

    Note over Cliente, API: PASO 4: Petición con Token ADMIN a ruta ADMIN
    Cliente->>Filtro: POST /apiproductos/create + Header Authorization: Bearer <token_admin>
    Filtro->>Security: Valida firma y establece rol ROLE_ADMIN
    Security->>API: Autorización concedida
    API-->>Cliente: 201 Created (Producto registrado exitosamente)
```

---

## 🛠️ 3. Componentes Implementados en el Proyecto

| Clase / Archivo | Ubicación | Responsabilidad |
|---|---|---|
| `JwtService.java` | `security/` | Genera, firma (HS256) y valida tokens JWT. Extrae *claims*, usuario y rol. |
| `JwtAuthenticationFilter.java` | `security/` | Intercepta cada petición HTTP, extrae `Authorization: Bearer <token>`, valida y carga el contexto de seguridad. |
| `UserDetailsServiceImpl.java` | `security/` | Carga el usuario desde `IUsuarioRepository` y le asigna las autoridades con prefijo `ROLE_`. |
| `SecurityConfig.java` | `security/` | Configura `SecurityFilterChain`, desactiva CSRF, define sesiones sin estado (*stateless*), protege rutas según roles (`hasRole("ADMIN")`) y enlaza el filtro JWT. |
| `JwtAuthenticationEntryPoint.java` | `security/` | Emite respuesta JSON clara con código **401 Unauthorized** cuando no hay token. |
| `CustomAccessDeniedHandler.java` | `security/` | Emite respuesta JSON con código **403 Forbidden** cuando el rol es insuficiente. |
| `AuthController.java` | `controller/` | Expone endpoints públicos `/api/auth/login` y `/api/auth/register`. |
| `DataInitializer.java` | `config/` | Al iniciar la aplicación, crea automáticamente los usuarios de prueba con contraseñas encriptadas en BCrypt. |
| `Tema7_JWT_RBAC_Postman_Collection.json` | Raíz | Colección completa de Postman lista para importar con pruebas automatizadas. |

---

## 🔑 4. Cómo se envía el Token en la Cabecera HTTP

En cada petición a una ruta protegida, el cliente debe incluir la cabecera estándar HTTP `Authorization`:

```http
POST /apiproductos/create HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBzZW5hLmNvbSIsInJvbCI6IkFETUlOIi...
```

* **Nombre de la cabecera:** `Authorization`
* **Formato:** `Bearer <espacio> <token_jwt>`
* El tipo `Bearer` significa "al portador" (quien posea el token tiene los derechos asociados).

---

## 🧪 5. Guía Práctica para la Dinámica en Clase con los Compañeros

### Usuarios Preconfigurados para la Demostración
Al arrancar el servidor, `DataInitializer` asegura que existan estos dos usuarios en la base de datos:

| Rol | Correo | Contraseña | ¿Puede crear/borrar productos? |
|---|---|---|---|
| **ADMIN** | `admin@sena.com` | `admin123` | ✅ **SÍ** (200 / 201) |
| **USER** | `user@sena.com` | `user123` | ❌ **NO** (403 Forbidden) |

### Pasos para los Compañeros:
1. **Abrir Postman** y hacer clic en **Import**.
2. Seleccionar el archivo `Tema7_JWT_RBAC_Postman_Collection.json`.
3. Ejecutar las peticiones en el siguiente orden:
   * **Paso 1: GET `/apiproductos/list`** $\rightarrow$ Ver que responde **200 OK** (es pública).
   * **Paso 2: POST `/apiproductos/create` (SIN TOKEN)** $\rightarrow$ Ver que responde **401 Unauthorized** ("Acceso denegado").
   * **Paso 3: POST `/api/auth/login` con `user@sena.com`** $\rightarrow$ Obtener token de usuario común.
   * **Paso 4: POST `/apiproductos/create` (CON TOKEN USER)** $\rightarrow$ Ver que responde **403 Forbidden** ("Acceso prohibido: se requiere rol ADMIN").
   * **Paso 5: POST `/api/auth/login` con `admin@sena.com`** $\rightarrow$ Obtener token de administrador.
   * **Paso 6: POST `/apiproductos/create` (CON TOKEN ADMIN)** $\rightarrow$ Ver que responde **201 Created** ("Producto creado").
   * **Paso 7: DELETE `/apiproductos/delete/{id}` (CON TOKEN ADMIN)** $\rightarrow$ Ver que responde **200 OK** ("Producto eliminado").

---

## 🚀 6. Pasos para Subir el Proyecto a GitHub

Desde la terminal en la carpeta del proyecto (`workspaceSpring3232460/springEcommerce`):

```bash
# 1. Verificar estado de archivos
git status

# 2. Agregar todos los cambios realizados
git add .

# 3. Crear el commit descriptivo
git commit -m "feat(security): implementacion completa de Spring Security 6, JWT y control de acceso basado en roles (RBAC)"

# 4. Subir los cambios a GitHub
git push origin main
```
