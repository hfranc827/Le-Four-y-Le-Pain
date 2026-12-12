# Backend — Sistema Web de Venta de Pizzas, Hamburguesas, Bebidas, Complementos y Combos

API REST desarrollada con **Java**, **Spring Boot 4.1.1**, **PostgreSQL**, **Spring Data JPA**, **Spring Security** y **JWT** para atender un frontend en React.

---

## 1. Descripción y Objetivos

El backend centraliza la lógica de negocio, validaciones, persistencia transaccional y control de acceso por roles para:

- **Portal del cliente (`USUARIO`)**: registro, inicio/cierre de sesión, perfil y cambio de contraseña, direcciones de entrega, exploración/búsqueda/filtrado del catálogo, personalización de productos, carrito persistente, aplicación de promociones, creación y seguimiento de pedidos (`DELIVERY` o `RECOJO_LOCAL`) y pago simulado.
- **Panel administrativo (`ADMINISTRADOR`)**: gestión de categorías, productos, grupos/opciones de personalización, promociones, pedidos (con flujo validado e historial de cambios de estado), clientes, consulta de pagos simulados, reportes/estadísticas (JSON y CSV) y configuración general del negocio.

### Alcance excluido en esta versión
- Recuperación de contraseña por correo electrónico.
- Favoritos, calificaciones y opiniones de productos.
- Notificaciones automáticas.
- Zonas de cobertura, costos de envío, horarios de atención o programación de recojo.
- Seguimiento GPS y gestión de repartidores.
- Inventario detallado de ingredientes.
- Cobros reales o integración con Stripe (solo **pago simulado** desacoplado mediante la interfaz `ProcesadorPago`).

---

## 2. Tecnologías y Dependencias

- **Java 21** (compilado en entorno con JDK 27 mediante `--release 21`)
- **Spring Boot 4.1.1** (`spring-boot-starter-webmvc`, `data-jpa`, `security`, `validation`, `devtools`)
- **PostgreSQL 18** (`org.postgresql:postgresql`)
- **JWT (`jjwt` 0.12.6)** + **BCrypt**
- **Lombok 1.18.48** (compatible con JDK 27)
- **Maven Wrapper (`mvnw.cmd`)**
- **H2** (solo en scope `test`, configurado en `MODE=PostgreSQL`)

---

## 3. Arquitectura por Capas

```text
backend/src/main/java/com/ventacomida/backend/
├── config/       # SecurityConfig, CORS, DataInitializer (admin inicial y config negocio)
├── controller/   # Controladores REST bajo /api/** y /api/admin/**
├── dto/
│   ├── request/  # Records de entrada validados con Jakarta Validation
│   └── response/ # Records de salida (sin exponer entidades ni secretos)
├── entity/       # Entidades JPA normalizadas
├── enums/        # Roles, estados de pedido/pago, tipos de descuento/selección
├── exception/    # ApiError, excepciones de negocio y GlobalExceptionHandler
├── mapper/       # DtoMapper para conversión entidad -> DTO
├── repository/   # Interfaces JpaRepository y JpaSpecificationExecutor
├── security/     # JwtService, JwtAuthenticationFilter, EntryPoint (401), AccessDenied (403)
└── service/      # Lógica de negocio transaccional e interfaz ProcesadorPago
```

### Decisiones técnicas adoptadas
1. **Cierre de sesión JWT (`RF-06`)**: cada `Usuario` mantiene un campo `tokenVersion` incluido en el claim `tv` del JWT; al cerrar sesión o cambiar contraseña se incrementa `tokenVersion`, invalidando tokens previos sin requerir tablas de sesiones.
2. **Desacoplamiento de pagos (`Sección 9.5`)**: `PagoService` delega el procesamiento a la interfaz `ProcesadorPago` (implementada en v1 por `SimuladorPagoProcesador`). Integrar Stripe en el futuro solo requiere una nueva implementación sin modificar `PedidoService`.
3. **Imágenes (`RF-21`, `RF-94`)**: los productos y la configuración del negocio almacenan URLs (`imagenUrl`, `logoUrl`).
4. **Integridad histórica (`RN-12`, `RN-20`)**: `PedidoDetalle` y `PedidoDetallePersonalizacion` almacenan una copia de nombres y precios vigentes al momento de la compra.

---

## 4. Casos de Uso del Sistema (CUS)

```mermaid
flowchart LR
    USR((USUARIO / Cliente))
    ADM((ADMINISTRADOR))

    USR --> CU1["Registrarse / Iniciar y Cerrar Sesión"]
    USR --> CU2["Gestionar Perfil, Direcciones y Contraseña"]
    USR --> CU3["Consultar Catálogo, Buscar y Filtrar"]
    USR --> CU4["Personalizar Producto y Gestionar Carrito"]
    USR --> CU5["Aplicar Promoción y Realizar Pedido"]
    USR --> CU6["Realizar Pago Simulado y Consultar Historial"]

    ADM --> CU7["Iniciar / Cerrar Sesión y Cambiar Contraseña"]
    ADM --> CU8["Gestionar Categorías, Productos y Personalizaciones"]
    ADM --> CU9["Gestionar Promociones"]
    ADM --> CU10["Gestionar Pedidos y Actualizar Estados"]
    ADM --> CU11["Consultar / Desactivar Clientes y Consultar Pagos"]
    ADM --> CU12["Consultar Reportes y Configurar Negocio"]
```

---

## 5. Configuración de PostgreSQL y Variables de Entorno

### Crear la base de datos en PostgreSQL
```sql
CREATE DATABASE venta_comida_db;
```

### Variables de entorno
| Variable | Descripción | Valor por defecto (`dev`) |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Perfil activo (`dev`, `prod`, `test`) | `dev` |
| `SERVER_PORT` | Puerto HTTP | `8080` |
| `DB_URL` | JDBC URL de PostgreSQL | `jdbc:postgresql://localhost:5432/venta_comida_db` |
| `DB_USERNAME` | Usuario de PostgreSQL | `postgres` |
| `DB_PASSWORD` | Contraseña de PostgreSQL | `postgres` |
| `JWT_SECRET` | Clave secreta Base64 (>= 256 bits) | Clave local de desarrollo |
| `JWT_EXPIRATION_MS` | Expiración del JWT en milisegundos | `86400000` (24h) |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos separados por coma | `http://localhost:5173,http://localhost:3000` |
| `ADMIN_EMAIL` | Correo del administrador inicial | `admin@ventacomida.local` |
| `ADMIN_PASSWORD` | Contraseña del administrador inicial | `Admin1234!` |

> En el perfil `prod`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` y `ADMIN_PASSWORD` son obligatorios y `spring.jpa.hibernate.ddl-auto` usa `validate`.

---

## 6. Comandos de Compilación, Pruebas y Ejecución

Desde la carpeta `backend/`:

```powershell
# Compilar
.\mvnw.cmd compile

# Ejecutar todas las pruebas automatizadas (usa H2 en modo PostgreSQL)
.\mvnw.cmd test

# Ejecutar el servidor en modo desarrollo (requiere PostgreSQL activo)
.\mvnw.cmd spring-boot:run
```

> Si en Windows ocurre `PKIX path building failed` al descargar dependencias por primera vez desde Maven Central, añadir `"-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT"`.

---

## 7. Catálogo de Endpoints REST

### Públicos y Autenticación
| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| `POST` | `/api/auth/registro` | Registro de nuevo cliente (`USUARIO`) | Público |
| `POST` | `/api/auth/login` | Inicio de sesión (devuelve JWT) | Público |
| `POST` | `/api/auth/logout` | Cierre de sesión (revoca token actual) | Autenticado |
| `GET` | `/api/categorias` | Listar categorías activas | Público |
| `GET` | `/api/catalogo/productos` | Buscar/filtrar/ordenar catálogo (`nombre`, `categoriaId`, `precioMin`, `precioMax`, `destacado`, `page`, `size`, `sort`) | Público |
| `GET` | `/api/catalogo/productos/destacados` | Listar productos destacados | Público |
| `GET` | `/api/catalogo/productos/{id}` | Detalle de producto y personalizaciones habilitadas | Público |
| `GET` | `/api/promociones/vigentes` | Listar promociones activas y vigentes | Público |
| `GET` | `/api/negocio` | Obtener información general del negocio | Público |

### Cliente Autenticado (`/api/perfil`, `/api/carrito`, `/api/pedidos`, `/api/pagos`)
| Método | Ruta | Descripción |
|---|---|---|
| `GET` / `PUT` | `/api/perfil` | Consultar / actualizar perfil propio |
| `PATCH` | `/api/perfil/password` | Cambiar contraseña validando la contraseña actual |
| `GET` / `POST` | `/api/perfil/direcciones` | Listar / registrar direcciones de entrega |
| `PUT` / `DELETE` | `/api/perfil/direcciones/{id}` | Actualizar / desactivar dirección propia |
| `GET` | `/api/carrito` | Consultar carrito (`?codigoPromocion=` opcional) |
| `POST` | `/api/carrito/items` | Agregar producto personalizado al carrito |
| `PATCH` | `/api/carrito/items/{itemId}` | Modificar cantidad del ítem |
| `DELETE` | `/api/carrito/items/{itemId}` | Eliminar ítem del carrito |
| `DELETE` | `/api/carrito` | Vaciar carrito |
| `POST` | `/api/carrito/validar-promocion?codigo=...` | Validar código promocional sobre el carrito actual |
| `POST` | `/api/pedidos` | Crear pedido desde el carrito (`DELIVERY` o `RECOJO_LOCAL`) |
| `GET` | `/api/pedidos` | Historial de pedidos propios |
| `GET` | `/api/pedidos/{id}` | Detalle e historial de estados de un pedido propio |
| `GET` | `/api/pedidos/{id}/pagos` | Consultar pagos de un pedido propio |
| `POST` | `/api/pagos/simulado/iniciar` | Iniciar pago simulado para un pedido propio |
| `POST` | `/api/pagos/simulado/{pagoId}/confirmar` | Confirmar o registrar fallo de pago simulado |

### Administración (`/api/admin/**` — Solo `ROLE_ADMINISTRADOR`)
| Módulo | Rutas |
|---|---|
| Categorías | `GET/POST /api/admin/categorias`, `GET/PUT/DELETE /api/admin/categorias/{id}`, `PATCH /api/admin/categorias/{id}/estado?activa=` |
| Productos | `GET/POST /api/admin/productos`, `GET/PUT/DELETE /api/admin/productos/{id}`, `PATCH /api/admin/productos/{id}/activo?activo=`, `PATCH /api/admin/productos/{id}/disponibilidad?disponible=` |
| Personalizaciones | `GET/POST /api/admin/personalizaciones/grupos`, `GET/PUT /api/admin/personalizaciones/grupos/{id}`, `PATCH /api/admin/personalizaciones/grupos/{id}/estado?activo=`, `POST /api/admin/personalizaciones/grupos/{grupoId}/opciones`, `PUT /api/admin/personalizaciones/opciones/{opcionId}`, `PATCH /api/admin/personalizaciones/opciones/{opcionId}/estado?activo=` |
| Promociones | `GET/POST /api/admin/promociones`, `GET/PUT /api/admin/promociones/{id}`, `PATCH /api/admin/promociones/{id}/estado?activa=` |
| Pedidos | `GET /api/admin/pedidos` (`estado`, `desde`, `hasta`, `clienteId`), `GET /api/admin/pedidos/{id}`, `PATCH /api/admin/pedidos/{id}/estado` |
| Clientes | `GET /api/admin/clientes` (`buscar`), `GET /api/admin/clientes/{id}`, `GET /api/admin/clientes/{id}/pedidos`, `PATCH /api/admin/clientes/{id}/estado?activo=` |
| Pagos | `GET /api/admin/pagos` (`estado`), `GET /api/admin/pagos/pedido/{pedidoId}` |
| Reportes | `GET /api/admin/reportes/resumen` (`desde`, `hasta`, `top`), `GET /api/admin/reportes/exportar` (CSV) |
| Negocio | `GET/PUT /api/admin/negocio` |
