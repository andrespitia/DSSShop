# app Android para la tienda de la Práctica 1

Práctica 3 · Desarrollo de Sistemas de Software basados en Componentes y Servicios · Máster en Ingeniería Informática (UGR)

Autor: Andrés Espitia Ramírez

DSSShop es una app Android (Java) que consume la API REST de la tienda desarrollada en la Práctica 1 (Spring Boot). Permite:

- consultar el **catálogo** de productos (nombre, precio, descripción, stock e imagen);
- gestionar un **carrito privado** (añadir, quitar, cambiar cantidades), que se conserva al cerrar la app;
- **comprar** el contenido del carrito, identificándose con usuario y contraseña;
- ver en un **mapa de Google** la ubicación del usuario y de los almacenes, con la distancia a cada uno y la ruta hasta ellos;
- **gestionar productos** (alta y borrado), solo para personal autorizado con rol ADMIN.

Además, el catálogo de productos en stock, con su descripción, se puede consultar desde el **navegador del móvil** en la web de la Práctica 1 (`/products`).

## 1. Requisitos

| Componente | Versión |
|---|---|
| Servidor | Proyecto `carrito-compra` (Práctica 1): Spring Boot 3.5.9, Java 17, H2 en memoria |
| IDE del servidor | STS / Eclipse con Spring Tools |
| Android Studio | Versión reciente con Android Gradle Plugin 9.5.1 |
| Dispositivo Android | **Android 15 (API 35) o superior** (`minSdk = 35`), en mi caso utilice coneccion a mi movil fisico pues no teng oproceso de virtualizacion pero la app puede validar si es un movil fisico o una virtualizacion  |
| Google Maps | Clave de API con Maps SDK for Android habilitado |

## 2. Instalación y ejecución

### 2.1 Servidor (Práctica 1)

1. En STS: **File → Import → Maven → Existing Maven Projects** → carpeta `carrito-compra`.
2. Ejecutar `TiendaApplication` **Run As → Spring Boot App** o, desde la carpeta del proyecto, `mvn spring-boot:run`.
3. Comprobar en el navegador del PC: `http://localhost:8080/api/products`.

Al arrancar se cargan productos, usuarios y almacenes de ejemplo.

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `usuario` | `usuario123` | USER|

### 2.2 App Android

1. En Android Studio: **File → Open** → carpeta del proyecto.
2. Clave de Google Maps se lee de app/src/main/res/values/google_maps_api.xml
3. Conectar un móvil (en mi caso) por USB con la **depuración USB** activada, o arrancar un **emulador**
4. Pulsar **Run ▶**.

**Conexión con el servidor.** `ApiClient` detecta automáticamente dónde se ejecuta la app:
la validacion se realizo por motivos de virtualizacion de mi pc, por ello se implemento este paso.

| Entorno | URL del servidor | Cómo llega al PC |
|---|---|---|
| Emulador | `http://10.0.2.2:8080/` | `10.0.2.2` es el PC anfitrión visto desde el emulador |
| Móvil físico por USB | `http://localhost:8080/` | Túnel `adb reverse tcp:8080 tcp:8080` |

La tarea Gradle adbReverse  ejecuta el adb reverse automáticamente antes de cada compilación en todos los dispositivos conectados, así que al pulsar Run no hay que hacer nada más. Si se instala la app sin Android Studio, o se reconecta el cable, se puede ejecutar a mano:

```
adb reverse tcp:8080 tcp:8080
```

### 2.3 Catálogo desde el navegador del móvil

Con el móvil conectado o en su efecto el emulador, abrir en Chrome `http://localhost:8080/products` o emulador: `http://10.0.2.2:8080/products`. Muestra los productos en stock con su descripción.

## 3. Dependencias

| Librería | Versión | Uso |
|---|---|---|
| Retrofit | 2.11.0 | Cliente HTTP para la API REST |
| Gson converter-gson | 2.11.0 | Conversión JSON ↔ objetos Java y guardado del carrito |
| OkHttp  |  | Credentials.basic() para la cabecera Basic Auth |
| RecyclerView | 1.4.0 | Listas de catálogo, carrito y gestión |
| Glide | 4.16.0 | Carga y caché de las imágenes de producto |
| Google Play Services Maps | 19.0.0 | Mapa de Google, marcadores y cámara |
| Google Play Services Location | 21.3.0 | Ubicación actual del usuario |
| AndroidX AppCompat, Material, ConstraintLayout | Las del proyecto | Interfaz |

## 4. Estructura del código

```
app/src/main/
├── AndroidManifest.xml          Permisos (INTERNET, ubicación), clave de Maps y pantallas
├── java/es/ugr/dss/dssshop/
│   ├── MainActivity.java        Catálogo (pantalla principal)
│   ├── CartActivity.java        Carrito
│   ├── CheckoutActivity.java    Confirmación de compra
│   ├── MapActivity.java         Mapa de almacenes
│   ├── AdminLoginActivity.java  Login de gestión para ADMIN
│   ├── AdminActivity.java       Alta y borrado de productos
│   ├── api/                     Acceso a la API REST
│   │   ├── ApiClient.java       Retrofit + detección emulador / móvil
│   │   ├── ApiProduct.java      GET/POST/DELETE api/products
│   │   ├── OrderApi.java        POST api/orders
│   │   ├── WarehouseApi.java    GET api/warehouses
│   │   ├── AuthApi.java         GET api/auth/me
│   │   ├── AdminSession.java    Credenciales del administrador 
│   │   └── ApiErrors.java       Mensajes de error de la API para el usuario
│   ├── model/                   Datos
│   │   ├── Product.java, Warehouse.java, UserInfo.java
│   │   ├── OrderItem.java       Línea del carrito product y  cantidad
│   │   ├── ShoppingCart.java    Carrito 
│   │   ├── OrderRequest.java    Cuerpo de POST api/orders
│   │   ├── OrderResponse.java   Respuesta de POST api/orders
│   │   └── ProductRequest.java  Cuerpo de POST api/products
│   └── adapter/                 Adaptadores de RecyclerView
│       ├── ProductAdapter.java, CartAdapter.java, AdminProductAdapter.java
└── res/
    ├── layout/                  activity_*.xml (pantallas) e item_*.xml (filas de las listas)
    └── values/                  textos, colores, tema y google_maps_api.xml
```

## 5. Endpoints de la API utilizados

Base: `http://<servidor>:8080`. Autenticación: HTTP Basic (`Authorization: Basic base64(usuario:contraseña)`).

| Método | Ruta | Acceso | Uso en la app | Respuestas |
|---|---|---|---|---|
| GET | `/api/products` | Público | Catálogo y lista de gestión | 200 |
| POST | `/api/products` | ADMIN | Alta de producto | 201, 400 (datos no válidos), 401, 403 |
| DELETE | `/api/products/{id}` | ADMIN | Borrado de producto | 204, 401, 403, 404 |
| GET | `/api/auth/me` | Autenticado | Comprobar credenciales y rol en el login de gestión | 200 (username, roles, admin), 401 |
| POST | `/api/orders` | Autenticado | Comprar el carrito | 201, 400, 401, 404, 409 |
| GET | `/api/warehouses` | Público | Almacenes para el mapa | 200 |

Ejemplos de cuerpos:

```json
POST /api/orders
{ "items": [ {"productId": 2, "quantity": 2}, {"productId": 4, "quantity": 1} ] }

POST /api/products
{ "name": "Aceitunas", "price": 3.15, "description": "Aceitunas aliñadas", "stock": 10 }
```

Otros endpoints del servidor, no usados por la app: `GET/PUT /api/products/{id}`, `GET /api/products/export` (ADMIN), `GET /api/orders` (pedidos del usuario), `GET /api/warehouses/{id}` y `/api/cart/**`.

Fuera de la API, la web `GET /products` muestra el catálogo para el navegador.

## 6. Seguridad

- **Autenticación:** HTTP Basic en cada petición protegida. Credenciales incorrectas → 401.
- **Autorización:** el servidor (Spring Security) solo permite crear o borrar productos al rol ADMIN; un usuario sin ese rol recibe 403. La app comprueba el rol con `/api/auth/me` para mostrar un mensaje claro, pero la protección real está en el servidor.
- Las credenciales del administrador se guardan **solo en memoria** (`AdminSession`), nunca en SharedPreferences.
- El carrito se guarda en SharedPreferences (privado de la app) y no contiene datos sensibles.
- Para el desarrollo local se usa HTTP sin cifrar (`usesCleartextTraffic="true"`). Basic Auth codifica la contraseña en Base64 pero no la cifra.
- La clave de Google Maps está restringida a Maps SDK for Android.


