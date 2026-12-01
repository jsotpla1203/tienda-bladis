# Documentación de la API REST — Bladis (`v1`)

* **URL Base:** `http://localhost:8080`
* **Formato de intercambio:** `application/json`
* **Autenticación:** Todas las rutas requieren cabecera `Authorization: Bearer <idToken>` emitida por Firebase Authentication.
* **Control de acceso:** Las rutas con prefijo `/api/admin/**` están restringidas a usuarios con rol `ADMIN`. Las peticiones sin token válido reciben `401 Unauthorized` y las realizadas con rol `CLIENTE` a rutas de administración reciben `403 Forbidden`.

---

## Formato de Respuestas de Error

Los errores de validación y negocio devuelven una estructura JSON estándar sin trazas internas (`server.error.include-message=always` y `server.error.include-stacktrace=never`):

```json
{
  "timestamp": "2026-12-01T10:30:00.000+00:00",
  "status": 409,
  "error": "Conflict",
  "message": "El SKU VG-ER-PS5-001 ya existe",
  "path": "/api/admin/videojuegos"
}
```

| Código HTTP | Significado | Cuándo se produce |
| :--- | :--- | :--- |
| **`200 OK`** | Éxito | Consultas, actualizaciones y operaciones sobre carrito o cancelaciones. |
| **`201 Created`** | Recurso creado | Creación de categoría, videojuego o confirmación de pedido. |
| **`204 No Content`** | Sin contenido | Borrado o retirada de recurso y vaciado completo del carrito. |
| **`400 Bad Request`** | Petición inválida | Campos obligatorios vacíos, rangos incoherentes (`precioMin > precioMax`), cantidades `< 1` o falta de dirección de envío. |
| **`401 Unauthorized`** | No autenticado | Cabecera `Authorization` ausente, mal formada o token de Firebase expirado/inválido. |
| **`403 Forbidden`** | Sin permisos | Usuario con rol `CLIENTE` intentando acceder a un endpoint `/api/admin/**`. |
| **`404 Not Found`** | No encontrado | ID o SKU inexistente, producto retirado en consulta pública o pedido de otro usuario. |
| **`409 Conflict`** | Conflicto de negocio | SKU o nombre duplicado, borrar categoría con juegos, stock insuficiente o transición de estado inválida. |

---

## 1. Categorías

| Método | Ruta | Rol | Descripción | DTO Entrada | DTO Salida | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/categorias` | Todos | Listar todas las categorías | — | `List<CategoriaDto>` | `200`, `401` |
| `GET` | `/api/categorias/{id}` | Todos | Consultar una categoría por ID | — | `CategoriaDto` | `200`, `401`, `404` |
| `GET` | `/api/categorias/{id}/videojuegos` | Todos | Listar videojuegos activos de una categoría | — | `List<VideojuegoResumenDto>` | `200`, `401`, `404` |
| `GET` | `/api/admin/categorias` | `ADMIN` | Listar categorías (panel administración) | — | `List<CategoriaDto>` | `200`, `401`, `403` |
| `POST` | `/api/admin/categorias` | `ADMIN` | Crear una nueva categoría | `CategoriaCrearDto` | `CategoriaDto` | `201`, `400`, `401`, `403`, `409` |
| `PUT` | `/api/admin/categorias/{id}` | `ADMIN` | Modificar una categoría existente | `CategoriaCrearDto` | `CategoriaDto` | `200`, `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/api/admin/categorias/{id}` | `ADMIN` | Eliminar una categoría sin videojuegos asociados | — | — | `204`, `401`, `403`, `404`, `409` |

---

## 2. Catálogo de Videojuegos

| Método | Ruta | Rol | Descripción | DTO Entrada | DTO Salida | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/videojuegos` | Todos | Buscar, filtrar y ordenar videojuegos activos | Query params (`VideojuegoFiltroDto`) | `List<VideojuegoResumenDto>` | `200`, `400`, `401`, `404` |
| `GET` | `/api/videojuegos/destacados` | Todos | Listar videojuegos activos marcados como destacados | — | `List<VideojuegoResumenDto>` | `200`, `401` |
| `GET` | `/api/videojuegos/sku/{sku}` | Todos | Consultar detalle de videojuego activo por SKU | — | `VideojuegoDetalleDto` | `200`, `401`, `404` |
| `GET` | `/api/videojuegos/{id}` | Todos | Consultar detalle de videojuego activo por ID | — | `VideojuegoDetalleDto` | `200`, `401`, `404` |
| `GET` | `/api/admin/videojuegos` | `ADMIN` | Listar todos los videojuegos (incluidos retirados) | — | `List<VideojuegoResumenDto>` | `200`, `401`, `403` |
| `GET` | `/api/admin/videojuegos/stock-bajo` | `ADMIN` | Listar videojuegos con `stock <= umbral` | Query param `?umbral=5` | `List<VideojuegoResumenDto>` | `200`, `401`, `403` |
| `POST` | `/api/admin/videojuegos` | `ADMIN` | Crear un nuevo videojuego | `VideojuegoCrearDto` | `VideojuegoDetalleDto` | `201`, `400`, `401`, `403`, `409` |
| `PUT` | `/api/admin/videojuegos/{id}` | `ADMIN` | Modificar datos de un videojuego | `VideojuegoCrearDto` | `VideojuegoDetalleDto` | `200`, `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/api/admin/videojuegos/{id}` | `ADMIN` | Retirar videojuego del catálogo (`activo = false`) | — | — | `204`, `401`, `403`, `404` |
| `PUT` | `/api/admin/videojuegos/{id}/stock` | `ADMIN` | Sumar o restar unidades de stock | `StockDto` | `VideojuegoDetalleDto` | `200`, `400`, `401`, `403`, `404`, `409` |
| `PUT` | `/api/admin/videojuegos/{id}/reactivar` | `ADMIN` | Reactivar un videojuego retirado (`activo = true`) | — | `VideojuegoDetalleDto` | `200`, `401`, `403`, `404` |

### Parámetros de consulta en `GET /api/videojuegos` (opcionales y combinables)

| Parámetro | Ejemplo | Descripción |
| :--- | :--- | :--- |
| `q` | `?q=zelda` | Búsqueda por texto en nombre o descripción (insensible a mayúsculas y tildes). |
| `categoriaId` | `?categoriaId=1` | Filtra por el identificador de la categoría. |
| `plataforma` | `?plataforma=PS5` | Filtra por consola/sistema (`PS5`, `SWITCH`, `PC`, `XBOX_SERIES_X`). |
| `precioMin` | `?precioMin=20` | Precio mínimo inclusivo (`400` si `precioMin > precioMax`). |
| `precioMax` | `?precioMax=60` | Precio máximo inclusivo. |
| `soloDisponibles` | `?soloDisponibles=true` | Si es `true`, devuelve solo videojuegos activos con `stock > 0`. |
| `orden` | `?orden=PRECIO` | Campo de ordenación: `NOMBRE`, `PRECIO` o `NOVEDAD`. |
| `direccion` | `?direccion=DESC` | Sentido de ordenación: `ASC` (por defecto) o `DESC`. |

---

## 3. Usuarios y Roles

| Método | Ruta | Rol | Descripción | DTO Entrada | DTO Salida | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/usuarios/me` | Todos | Obtener perfil y rol del usuario autenticado | — | `UsuarioDto` | `200`, `401` |
| `PUT` | `/api/usuarios/me` | Todos | Actualizar nombre y dirección de envío propia | `UsuarioActualizarDto` | `UsuarioDto` | `200`, `400`, `401` |
| `GET` | `/api/admin/usuarios` | `ADMIN` | Listar todos los usuarios registrados | — | `List<UsuarioDto>` | `200`, `401`, `403` |
| `PUT` | `/api/admin/usuarios/{id}/rol` | `ADMIN` | Cambiar el rol de un usuario (`CLIENTE` o `ADMIN`) | `CambiarRolDto` | `UsuarioDto` | `200`, `400`, `401`, `403`, `404` |

---

## 4. Carrito de Compra

Cada usuario dispone de su propia cesta en memoria asociada a su `uid` de Firebase. El servidor calcula en `BigDecimal` los subtotales, gastos de envío (`4.99 €` si `subtotal < 50.00 €`, gratis a partir de `50.00 €`) y los avisos de disponibilidad.

| Método | Ruta | Rol | Descripción | DTO Entrada | DTO Salida | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/carrito` | Todos | Consultar líneas del carrito, totales y avisos | — | `CarritoDto` | `200`, `401` |
| `POST` | `/api/carrito/lineas` | Todos | Añadir producto al carrito (suma cantidad si ya existe) | `LineaCarritoCrearDto` | `CarritoDto` | `200`, `400`, `401`, `404`, `409` |
| `PUT` | `/api/carrito/lineas/{productoId}` | Todos | Modificar la cantidad exacta de una línea existente | `LineaCarritoActualizarDto` | `CarritoDto` | `200`, `400`, `401`, `404`, `409` |
| `DELETE` | `/api/carrito/lineas/{productoId}` | Todos | Eliminar un producto concreto del carrito | — | `CarritoDto` | `200`, `401`, `404` |
| `DELETE` | `/api/carrito` | Todos | Vaciar por completo el carrito | — | — | `204`, `401` |

---

## 5. Pedidos

Al confirmar un pedido se validan todas las líneas de forma atómica, se congelan los precios y nombres en `LineaPedido`, se descuenta el stock y se vacía el carrito.

| Método | Ruta | Rol | Descripción | DTO Entrada | DTO Salida | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/pedidos` | Todos | Confirmar carrito y crear pedido en estado `PENDIENTE` | `PedidoCrearDto` *(opcional)* | `PedidoDto` | `201`, `400`, `401`, `409` |
| `GET` | `/api/pedidos` | Todos | Listar pedidos del usuario actual (filtro opcional `?estado=`) | Query param `?estado=` | `List<PedidoDto>` | `200`, `401` |
| `GET` | `/api/pedidos/{id}` | Todos | Ver detalle de un pedido propio (`404` si es de otro usuario) | — | `PedidoDto` | `200`, `401`, `404` |
| `PUT` | `/api/pedidos/{id}/cancelar` | Todos | Cancelar pedido propio (`PENDIENTE` o `PAGADO`) y reponer stock | — | `PedidoDto` | `200`, `401`, `404`, `409` |
| `GET` | `/api/admin/pedidos` | `ADMIN` | Listar todos los pedidos (`?estado=&desde=&hasta=&email=`) | Query params | `List<PedidoDto>` | `200`, `401`, `403` |
| `GET` | `/api/admin/pedidos/{id}` | `ADMIN` | Ver detalle de cualquier pedido | — | `PedidoDto` | `200`, `401`, `403`, `404` |
| `PUT` | `/api/admin/pedidos/{id}/estado` | `ADMIN` | Avanzar o cancelar el estado de un pedido | `CambiarEstadoPedidoDto` | `PedidoDto` | `200`, `400`, `401`, `403`, `404`, `409` |

### Ciclo de vida de estados (`EstadoPedido`)
* **Flujo normal:** `PENDIENTE` $\rightarrow$ `PAGADO` $\rightarrow$ `ENVIADO` $\rightarrow$ `ENTREGADO`
* **Cancelación (`CANCELADO`):** Permitida únicamente desde `PENDIENTE` o `PAGADO`; repone automáticamente las unidades al stock del catálogo. Cualquier otra transición devuelve `409 Conflict`.