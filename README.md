# Documentación Técnica — Aplicación Móvil EVA

**Equipo de desarrollo:** Fernanda Fajardo, Valentina Murat, Amaro Gutiérrez  
**Asignatura:** Desarrollo de Aplicaciones Móviles — DUOC UC  
**Profesora:** Nancy Bernal  

---

## 1. Descripción del Proyecto
**EVA** es una aplicación móvil nativa para Android orientada al seguimiento personalizado del ciclo menstrual y la observación de patrones de cristalización salival (estructuras de helechos) combinados con el método sintotérmico.

La solución cumple cuatro principios de diseño:
1. Separación de responsabilidades mediante arquitectura **MVVM**.
2. Control de acceso basado en roles (**RBAC**: `USER` y `ADMIN`).
3. Consentimiento explícito de la usuaria para el envío de analítica anonimizada.
4. Cifrado de comunicaciones en tránsito mediante **HTTPS / TLS**.

---

## 2. Arquitectura del Sistema

### Cliente Android (MVVM)
Desarrollado en **Kotlin** y **Jetpack Compose** bajo **Material Design 3**, estructurado en cuatro capas:
* `ui`: Pantallas declarativas en Jetpack Compose, navegación animada (`AnimatedContent`) e indicadores dinámicos (`animateFloatAsState`).
* `viewmodel`: Gestión de estado reactivo mediante `StateFlow` y ejecución asíncrona con **Corrutinas de Kotlin**.
* `network / dto`: Consumo de API REST con **Retrofit 2**, **OkHttp 3** (interceptores de sesión) y serialización JSON con **Gson**.
* `data`: Persistencia local híbrida mediante **Room / SQLite** (bitácora diaria, usuarios y caché de artículos) y **SharedPreferences** (token de sesión y estado de consentimiento de privacidad).

### Backend Distribuido y Despliegue en AWS EC2
El servidor está alojado en una instancia **AWS EC2 (Ubuntu Linux)** con **Java 17**, **Spring Boot 3**, **Spring Security** y **Spring Data JPA**:
* **Proxy Inverso y SSL:** **Nginx** termina las conexiones **HTTPS (TLS 1.2 / 1.3)** usando certificados de **Let's Encrypt (Certbot)** vinculados al dominio dinámico **DuckDNS** (`https://eva-app.duckdns.org/`) y enruta cada petición al puerto interno correspondiente.
* **Resiliencia operativa:** Archivo de intercambio (`swap`) de **1 GB** en `/etc/fstab` y supervisión continua mediante servicios `systemd` (`eva-login.service`, `eva-educacion.service`, `eva-estadisticas.service`) con política `Restart=always`.

---

## 3. Microservicios y Bases de Datos (MySQL 8)

El backend se divide en tres microservicios independientes, cada uno con su propia base de datos relacional en **MySQL 8**:

| Microservicio | Puerto Interno | Ruta Pública (Nginx) | Base de Datos MySQL | Responsabilidad Principal |
| :--- | :---: | :--- | :--- | :--- |
| **`eva-login`** | `8080` | `/` | `eva_db` | Registro, inicio de sesión, cifrado BCrypt y gestión de roles (`USER` / `ADMIN`). |
| **`eva-educacion`** | `8081` | `/educacion/` | `eva_educacion_db` | Catálogo público de artículos educativos y CRUD administrativo con carga de imágenes (`multipart/form-data`). |
| **`eva-estadisticas`** | `8082` | `/estadisticas/` | `eva_estadisticas_db` | Recepción de aportes anonimizados y consolidación de métricas globales. |

### Persistencia Local en Android (Room / SQLite)
Para operar sin conexión y resguardar la privacidad de los registros íntimos en el dispositivo:
* `UsuarioEntidad`: Perfil y sesión local.
* `RegistroDiarioEntidad`: Bitácora diaria (patrón de cristalización, temperatura basal, flujo cervical, síntomas, emociones y rutas de muestras fotográficas).
* `ArticuloEducativoEntidad`: Almacenamiento local de artículos consultados.

---

## 4. Endpoints Utilizados (Microservicios y Servicios Externos)

* **URL Base:** `https://eva-app.duckdns.org/`
* **Formato:** JSON (`UTF-8`, `Content-Type: application/json`), fechas en estándar ISO 8601 (`AAAA-MM-DD`).
* **Autenticación Administrativa:** Las rutas `/admin/**` requieren cabecera `Authorization: Basic <credenciales_base64>` (configurada mediante `EVA_ADMIN_USER` y `EVA_ADMIN_PASSWORD`).
* **Códigos de estado HTTP:** `200 OK`, `201 Created`, `204 No Content`, `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `404 Not Found`.

### A. Servicio de Usuarios y Autenticación (`eva-login`)
| Método | Endpoint | Acceso | Descripción |
| :---: | :--- | :---: | :--- |
| `POST` | `/api/auth/login` | Público | Autentica credenciales y devuelve perfil y rol (`USER` / `ADMIN`). |
| `POST` | `/api/auth/register` | Público | Registra una nueva cuenta validando correo único y contraseña (mín. 8 caracteres). |
| `GET` | `/actuator/health` | Público | Verifica el estado de salud del microservicio. |

### B. Servicio de Educación (`eva-educacion` — prefijo `/educacion/`)
| Método | Endpoint | Acceso | Descripción |
| :---: | :--- | :---: | :--- |
| `GET` | `/educacion/articulos` | Público | Lista todos los artículos educativos publicados. |
| `GET` | `/educacion/articulos/{id}` | Público | Obtiene el detalle completo de un artículo específico. |
| `POST` | `/educacion/admin/articulos` | `ADMIN` | Crea y publica un nuevo artículo educativo. |
| `PUT` | `/educacion/admin/articulos/{id}` | `ADMIN` | Actualiza un artículo existente. |
| `DELETE` | `/educacion/admin/articulos/{id}` | `ADMIN` | Elimina un artículo del catálogo. |

### C. Servicio de Estadísticas (`eva-estadisticas` — prefijo `/estadisticas/`)
| Método | Endpoint | Acceso | Descripción |
| :---: | :--- | :---: | :--- |
| `GET` | `/estadisticas/estado` | Público | Verifica la disponibilidad del servicio de estadísticas. |
| `POST` | `/estadisticas/estadisticas/aportes` | Público (con consentimiento) | Envía conteo anonimizado (`sinHelechos`, `helechos`, `helechosMarcados`, `esPrueba`). |
| `GET` | `/estadisticas/admin/estadisticas/resumen` | `ADMIN` | Devuelve totales y porcentajes globales consolidados. |
| `GET` | `/estadisticas/admin/estadisticas/patrones` | `ADMIN` | Devuelve la distribución detallada por tipo de patrón salival. |

### D. Servicios Externos e Infraestructura
* **DuckDNS (`eva-app.duckdns.org`):** Resolución de DNS vinculada a la IP pública de la instancia EC2.
* **Let's Encrypt / Certbot:** Emisión y renovación automática de certificados SSL/TLS.
* **Amazon Web Services (AWS EC2):** Infraestructura en la nube que aloja los microservicios, Nginx y MySQL 8.

---

## 5. Pasos para Ejecutar y Desplegar

### Ejecución del Cliente Android (Código Fuente)
1. Clonar el repositorio y abrir el proyecto en **Android Studio** (con **JDK 17**).
2. Esperar la sincronización de **Gradle**.
3. Ejecutar en un dispositivo físico (**Android 8.0 / API 26** o superior) o emulador con acceso a internet mediante **Run (`▶`)**.

### Instalación mediante APK Firmado (`release`)
1. Transferir el archivo **`app-release.apk`** (firmado con keystore `.jks` RSA y apuntando a `https://eva-app.duckdns.org/`) al dispositivo Android.
2. Habilitar la instalación desde orígenes desconocidos si el sistema lo solicita e instalar la aplicación.

### Verificación de Servicios en el Servidor (AWS EC2)
```bash
sudo systemctl status eva-login.service
sudo systemctl status eva-educacion.service
sudo systemctl status eva-estadisticas.service
curl -I [http://127.0.0.1:8080/actuator/health](http://127.0.0.1:8080/actuator/health)
```

---

## 6. Pruebas Unitarias
Las pruebas automatizadas se encuentran en `app/src/test/java/com/example/eva/` y se ejecutan en entorno JVM local mediante **JUnit 4** y **Gradle**:
```bash
./gradlew test
```
Cubren la validación de conteo y filtrado de patrones salivales, reglas de autenticación y consentimiento en `SharedPreferences`, cálculo del ciclo menstrual y serialización JSON de los DTOs (`ArticuloDto`, `ResumenResponseDto`).
