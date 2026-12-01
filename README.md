# Bladis — Tienda Online de Videojuegos (Backend API REST)

API REST desarrollada con **Spring Boot** para la gestión integral de una tienda online de videojuegos: catálogo, búsqueda con filtros y ordenación, autenticación con Firebase, gestión de usuarios por roles, carrito de compra y ciclo de vida de pedidos.

> **Nota sobre la Versión 1 (`v1`):**
> En esta primera entrega los datos del catálogo, carrito y pedidos se almacenan en memoria (se reinician al detener el servidor), mientras que la autenticación y el registro de usuarios se gestionan mediante Firebase.

---

## Equipo de Desarrollo y Ramas de Git

| Integrante | Rama personal |
| :--- | :--- |
| **José Ángel** | `jose` | 
| **Martín** | `martin` | 

---

## Diseño del Dominio (Adaptación de Clases)

Para adaptar el modelo genérico de tienda online a la temática de venta de videojuegos, las entidades se han definido en `com.tienda.bladis.models` de la siguiente forma:

- **`Producto` → `Videojuego`:** Añade dos atributos propios de la temática:
  - `plataforma` (enumerado `Plataforma`: `PS5`, `SWITCH`, `PC`, `XBOX_SERIES_X`, etc.).
  - `desarrolladora` (`String` con el nombre del estudio creador).
- **`Categoria`:** Agrupa los videojuegos por género (*RPG*, *Aventura*, *Shooter*, *Terror*, etc.).
- **`Usuario`:** Almacena el perfil del usuario vinculado a su `uid` de Firebase, su correo, dirección de envío y rol (`CLIENTE` o `ADMIN`).
- **`Carrito` y `LineaCarrito`:** Gestionan la cesta temporal en memoria por cada usuario autenticado.
- **`Pedido` y `LineaPedido`:** Registran las compras confirmadas con código legible (`PED-2026-0001`), copia histórica de precios/nombres y control de estados (`PENDIENTE`, `PAGADO`, `ENVIADO`, `ENTREGADO`, `CANCELADO`).

---

## Estructura del Repositorio

```text
proyecto-tienda/
├── backend/
│   └── bladis/                  # Proyecto Spring Boot (Maven, Java 21)
│       ├── src/main/java/com/tienda/bladis/
│       │   ├── config/          # Configuración de Firebase Admin SDK y filtro de seguridad
│       │   ├── controllers/     # Controladores REST (/api/...)
│       │   ├── dtos/            # Objetos de transferencia de datos (entrada y salida)
│       │   ├── enums/            # Rol, EstadoPedido, Plataforma, Orden, Direccion
│       │   ├── exceptions/      # Excepciones personalizadas con @ResponseStatus
│       │   ├── models/          # Modelos del dominio
│       │   └── services/        # Lógica de negocio y datos en memoria
│       └── src/main/resources/
│           └── application-example.properties
├── docs/
│   ├── api.md                   # Tabla completa de endpoints, DTOs y códigos HTTP
│   └── memorias/                # Memoria del proyecto en PDF
└── README.md
```

---

## Requisitos Previos

- **Java JDK 21** instalado y configurado en el `PATH`.
- **Maven 3.9+** (o uso del *Maven Wrapper* `mvnw` incluido en el proyecto).
- **Archivos de configuración y pruebas entregados en Moodle:**
  - `firebase-service-account.json` (clave privada de la cuenta de servicio de Firebase).
  - `application.properties` (configuración local de la aplicación).
  - Colección de **Postman** exportada (`.json`) para ejecutar las peticiones.
- **Postman** instalado para importar la colección y probar los endpoints.

---

## Configuración Inicial (Archivos entregados en Moodle)

Por motivos de seguridad, las credenciales privadas (`firebase-service-account.json`) y el archivo `application.properties` están excluidos del repositorio mediante `.gitignore`. En el repositorio se incluye únicamente `application-example.properties` como plantilla de referencia.

Antes de arrancar el servidor, coloca los dos archivos adjuntos en la entrega de Moodle dentro de la carpeta de recursos del proyecto:

```text
backend/bladis/src/main/resources/
├── application.properties          # Archivo entregado en Moodle
├── application-example.properties  # Plantilla incluida en el repositorio
└── firebase-service-account.json   # Archivo entregado en Moodle
```

### Contenido de referencia de `application.properties`

El archivo `application.properties` entregado en Moodle ya incluye la ruta a las credenciales, el correo del administrador y los parámetros de negocio del carrito:

```properties
spring.application.name=bladis

# Respuestas de error limpias (sin trazas internas)
server.error.include-message=always
server.error.include-stacktrace=never

# Ruta de credenciales de Firebase y correos con rol ADMIN
firebase.credentials.path=classpath:firebase-service-account.json
tienda.admins=admin@bladis.com

# Parámetros de negocio para carrito y gastos de envío
tienda.carrito.max-unidades-por-producto=10
tienda.envio.coste=4.99
tienda.envio.gratis-desde=50.00
```

**Importante:** No subas al repositorio el archivo `firebase-service-account.json`, ya que contiene credenciales privadas.

---

## Cómo Arrancar la Aplicación

### Opción A: Desde la terminal (Maven Wrapper)

Sitúate en la carpeta del proyecto Spring Boot y ejecuta el comando correspondiente a tu sistema operativo:

```bash
cd backend/bladis

# En Linux / macOS:
./mvnw spring-boot:run

# En Windows (PowerShell / CMD):
mvnw.cmd spring-boot:run
```

### Opción B: Desde IntelliJ IDEA

1. Abre la carpeta `backend/bladis` como proyecto Maven en IntelliJ IDEA.
2. Espera a que Maven descargue las dependencias definidas en `pom.xml`.
3. Ejecuta el método `main` de la clase **`com.tienda.bladis.BladisApplication`**.

Cuando el arranque finalice, la API quedará escuchando en:

**http://localhost:8080**

---

## Pruebas con Postman y Usuarios de Prueba

Todas las rutas de la API están protegidas y requieren una cabecera `Authorization: Bearer <token>` emitida por Firebase Authentication.

### Usuarios de prueba configurados en Firebase

| Rol | Correo electrónico | Contraseña | Descripción |
| :--- | :--- | :--- | :--- |
| **`ADMIN`** | `admin@bladis.com` | `[Indicar contraseña de prueba]` | Acceso total, gestión de catálogo, stock, roles y estados de pedidos. |
| **`CLIENTE`** | `cliente@bladis.com` | `[Indicar contraseña de prueba]` | Consulta de catálogo, gestión de perfil, carrito y creación/cancelación de pedidos propios. |

### Pasos para probar la colección entregada en Moodle

1. Abre **Postman**, pulsa **Import** e importa el archivo `.json` de la colección adjunto en la entrega de Moodle.
2. Abre la petición **`POST` Login Firebase**, que ya viene configurada con la `Web API Key` del proyecto y las credenciales de prueba, y pulsa **Send**.
3. El script incluido en la pestaña *Post-response* extraerá automáticamente el `idToken` de la respuesta y lo guardará en la variable de colección **`{{token}}`**.
4. Ejecuta cualquiera de las demás peticiones de la colección: todas heredan automáticamente la autorización **`Bearer {{token}}`**.
5. Para cambiar entre la cuenta de administrador y la de cliente, basta con cambiar el correo y la contraseña en el cuerpo de la petición de Login y volver a pulsar **Send**.

---

## Documentación de la API

Para consultar el listado detallado de rutas, parámetros, DTOs y códigos de estado HTTP, revisa el archivo:
[**Documentación de la API REST — docs/api.md**](docs/api.md)