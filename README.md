
# EVA – Aplicación de Seguimiento del Ciclo Menstrual

## 1. Descripción del proyecto

EVA es una aplicación móvil desarrollada para apoyar el seguimiento y conocimiento del ciclo menstrual mediante el registro de síntomas, observaciones y patrones de cristalización de saliva.

La aplicación busca entregar información educativa y facilitar el seguimiento personal del ciclo menstrual.

## 2. Objetivo

Desarrollar una aplicación móvil que permita a las usuarias registrar información diaria, consultar su calendario menstrual y acceder a contenido educativo relacionado con el ciclo menstrual y los patrones de cristalización.

## 3. Tecnologías utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Room
- SQLite
- Gradle

## 4. Funcionalidades principales

- Registro de usuarios.
- Inicio de sesión.
- Registro diario de observaciones.
- Seguimiento del ciclo menstrual.
- Registro de síntomas y emociones.
- Calendario del ciclo.
- Almacenamiento local de información.
- Sección de educación con artículos informativos.
- Administración del contenido educativo.

## 5. Arquitectura y almacenamiento

La aplicación utiliza Room como biblioteca de persistencia sobre SQLite para almacenar información localmente.

Los datos personales, registros diarios, síntomas, calendario y fotografías se mantienen en el dispositivo.

El contenido educativo podrá conectarse posteriormente a un microservicio mediante una API REST.

## 6. Requisitos para ejecutar el proyecto

- Android Studio instalado.
- JDK compatible con la versión de Gradle del proyecto.
- Android SDK configurado.
- Emulador Android o dispositivo físico.
- Conexión a Internet para descargar dependencias cuando sea necesario.

## 7. Instalación y ejecución

1. Descargar o clonar el repositorio del proyecto.
2. Abrir Android Studio.
3. Seleccionar **Open** y buscar la carpeta principal de EVA.
4. Esperar a que finalice la sincronización de Gradle.
5. Conectar un dispositivo Android o iniciar un emulador.
6. Presionar el botón **Run** para ejecutar la aplicación.

## 8. Estructura del proyecto

La organización general del código es la siguiente:

- `data/`: contiene entidades y componentes relacionados con los datos.
- `data/Entity/`: contiene las entidades de Room.
- `data/local/`: contiene la base de datos y los DAO.
- `ui/`: contiene las pantallas y componentes visuales.
- `viewmodel/`: contiene la lógica de presentación y gestión de estados.
- `MainActivity.kt`: punto de entrada de la aplicación.

  ## 9. Endpoints utilizados (API externa y microservicio)

La aplicación se comunica mediante **Retrofit** (formato JSON sobre **HTTPS**) con el backend desplegado en **AWS EC2**, resuelto dinámicamente a través de **DuckDNS**.

* **URL Base:** `https://eva-app.duckdns.org/`

### Microservicio propio (Backend EVA)

| Módulo | Método | Endpoint | Descripción |
| :--- | :---: | :--- | :--- |
| **Educación** | `GET` | `/educacion/articulos` | Obtiene el listado de artículos educativos publicados sobre cristalización y ciclo menstrual. |
| **Educación (Admin)** | `POST` | `/educacion/articulos` | Crea y publica un nuevo artículo educativo (requiere rol `ADMIN`). |
| **Educación (Admin)** | `PUT` | `/educacion/articulos/{id}` | Actualiza el contenido de un artículo existente. |
| **Educación (Admin)** | `DELETE` | `/educacion/articulos/{id}` | Elimina un artículo del módulo educativo. |
| **Estadísticas** | `POST` | `/estadisticas/aportes` | Envía el conteo anónimo de patrones de cristalización (`sinHelechos`, `helechos`, `helechosMarcados`). |
| **Estadísticas** | `GET` | `/estadisticas/resumen` | Consulta las métricas globales anónimas recopiladas por la comunidad. |

## 10. Base de datos

EVA emplea una arquitectura de persistencia híbrida que combina almacenamiento local en el dispositivo móvil y almacenamiento centralizado en la nube:

### Base de datos local (Android — Room y SQLite)
Utiliza **Room** sobre **SQLite** para conservar de forma privada y sin conexión la información registrada en el teléfono:
* `UsuarioEntidad`: Datos de sesión y perfil local de la usuaria.
* `RegistroDiarioEntidad`: Bitácora personal del ciclo menstrual, patrones de cristalización, síntomas, emociones y temperatura.
* `ArticuloEducativoEntidad`: Caché local de los contenidos educativos consultados.

### Base de datos remota (Backend AWS — MySQL)
El microservicio en **Spring Boot** se conecta mediante **Spring Data JPA** a una base de datos relacional **MySQL** alojada en la instancia **AWS EC2**, encargada de persistir de forma centralizada:
* Cuentas de usuario y asignación de roles (`USER` / `ADMIN`).
* Catálogo de artículos educativos publicados y administrados desde la app.
* Registros estadísticos anónimos de patrones de cristalización aportados por la comunidad.
  
## 11. Consideraciones importantes

- La información personal se almacena localmente.
- Los registros del ciclo son privados.
- El contenido educativo tiene carácter informativo.
- EVA no confirma por sí sola la ovulación.
- EVA no es un método anticonceptivo.

## 12. Estado del proyecto

Proyecto académico desarrollado para la asignatura Desarrollo de Aplicaciones Móviles.

